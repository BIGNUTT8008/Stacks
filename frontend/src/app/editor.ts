import {Component,Input,Output,EventEmitter,OnInit,ViewChild,inject,DestroyRef} from '@angular/core';
import {AbstractControl,FormGroup,FormControl,ReactiveFormsModule,Validators,ValidatorFn} from '@angular/forms';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {HttpErrorResponse} from '@angular/common/http';
import {Kind,Row,value,ApiError} from './models';
import {Api,Snapshot} from './api';
import {label,display} from './config';
import {Confirm} from './shared';

@Component({selector:'field-error',template:`
@if(control.touched && (control.invalid || server)){
  <small class="text-danger" role="alert">{{server||message}}</small>
}`})
export class FieldError {
  @Input({required:true}) control!:AbstractControl;
  @Input() server='';
  @Input() hint='';
  get message(){
    const e=this.control.errors??{};
    if(e['required'])return 'This field is required.';
    if(e['maxlength'])return 'Maximum '+e['maxlength'].requiredLength+' characters.';
    if(e['email'])return 'Enter a valid email address.';
    if(e['date'])return e['date'];
    return this.hint||'Check the format.';
  }
}

type Option={id:string|number;text:string};
type Field={key:string;type:string;options?:Option[];hint:string;required:boolean};
@Component({selector:'desk-editor',imports:[ReactiveFormsModule,FieldError,Confirm],template:`
<form class="panel editor" [formGroup]="form" (ngSubmit)="submit()" novalidate>
  <div class="row g-4">
  @for(f of fields;track f.key){
    <div class="col-md-6">
    <label class="form-label" [for]="f.key">{{label(f.key)}} {{f.required?'*':''}}</label>
    @if(f.options){
      <select class="form-select" [id]="f.key" [formControlName]="f.key">
        <option [ngValue]="null" disabled>Choose {{label(f.key).toLowerCase()}}</option>
        @for(o of f.options;track o.id){<option [ngValue]="o.id">{{o.text}}</option>}
      </select>
      @if(!f.options.length){<small class="text-danger">No eligible records. Check inventory or membership.</small>}
    } @else {
      <input class="form-control" [id]="f.key" [type]="f.type" [formControlName]="f.key"
        [attr.readonly]="f.key==='reservationDate' ? true : null">
      @if(kind==='books' && f.key==='isbn'){
        <button type="button" class="btn btn-sm btn-outline-secondary mt-2" [disabled]="lookupBusy||busy" (click)="lookupIsbn()">
          {{lookupBusy?'Looking up…':'Look up via Open Library'}}
        </button>
        @if(lookupNote){<small class="d-block mt-1 text-success" role="status">{{lookupNote}}</small>}
        @if(lookupError){<small class="d-block mt-1 text-danger" role="alert">{{lookupError}}</small>}
      }
    }
    @if(f.hint){<small class="d-block mt-1">{{f.hint}}</small>}
    <field-error [control]="form.controls[f.key]" [server]="error?.fields?.[f.key]||''" [hint]="f.hint"/>
    </div>
  }
  </div>
  <hr><button class="btn btn-primary" [disabled]="busy">{{busy?'Saving…':action}}</button>
</form>
<desk-confirm #confirm (accepted)="send()"/>`})
export class Editor implements OnInit {
  @Input({required:true}) data!:Snapshot;
  @Input({required:true}) kind!:Kind;
  @Input({required:true}) action!:string;
  @Input() row?:Row;
  @Input() fulfill=false;
  @Input() error?:ApiError;
  @Input() busy=false;
  @Output() save=new EventEmitter<Record<string,any>>();
  @ViewChild('confirm') confirm!:Confirm;
  private api=inject(Api);
  private destroy=inject(DestroyRef);
  form=new FormGroup<Record<string,FormControl>>({});
  fields:Field[]=[];
  label=label;
  lookupBusy=false;
  lookupNote='';
  lookupError='';

  ngOnInit(){
    const d=this.data, today=d.dashboard.today;
    const initial=(key:string)=>this.row?value(this.row,key):undefined;
    const later=new Date(today+'T00:00:00Z');
    later.setUTCDate(later.getUTCDate()+14);
    const end=later.toISOString().slice(0,10);
    const add=(key:string,type='text',max=0,required=true,defaultValue:any=null,
               checks:ValidatorFn[]=[],hint='',options?:Option[])=>{
      const validators=[...checks];
      if(required) validators.push(Validators.required,c=>typeof c.value==='string'&&!c.value.trim()?{required:true}:null);
      if(max) validators.push(Validators.maxLength(max));
      this.fields.push({key,type,options,hint,required});
      this.form.addControl(key,new FormControl(initial(key)??defaultValue,validators));
    };
    const select=(key:string,opts:Option[],def:any=null)=>add(key,'select',0,true,def,[],'',opts);
    const states=(key:string,items:string[])=>select(key,items.map(id=>({id,text:id})),items[0]);
    const date=(key:string,def:string,min:string,max?:string)=>{
      add(key,'date',0,true,def,[c=>{
        const lower=this.form.controls[min]?.value??min;
        if(lower && c.value<lower)return {date:'Use '+lower+' or later.'};
        if(max && c.value>max)return {date:'Cannot be in the future.'};
        return null;
      }]);
      this.form.controls[min]?.valueChanges.subscribe(()=>this.form.controls[key].updateValueAndValidity());
    };
    const reader=()=>select('memberId',d.members.filter(m=>m.memberStatus==='ACTIVE')
      .map(m=>({id:m.memberId,text:m.fullName+' · '+m.membershipNumber})));
    const title=()=>select('bookId',d.books.filter(b=>this.kind==='reservations'?
      !d['book-copies'].some(c=>c.bookId===b.bookId&&c.copyStatus==='AVAILABLE'):
      !this.row||b.bookId===initial('bookId')).map(b=>({id:b.bookId,text:b.title+' · '+b.isbn})));
    if(this.kind==='books'){
      add('title','text',200);
      add('authorName','text',160);
      add('isbn','text',13,true,null,[Validators.pattern(/^([0-9]{9}[0-9X]|97[89][0-9]{10})$/)],'ISBN-10 or ISBN-13 without hyphens.');
      add('publisher','text',150,false);
      add('category','text',80,false);
      add('publicationYear','number',0,false,null,[Validators.min(1),Validators.max(+today.slice(0,4)),Validators.pattern(/^[0-9]+$/)],'Whole year up to '+today.slice(0,4)+'.');
    } else if(this.kind==='members'){
      add('membershipNumber','text',40);
      add('fullName','text',120);
      add('email','email',180,true,null,[Validators.email,Validators.pattern(/^[^ @]+@[^ @]+[.][^ @]+$/)],'Use a complete email address.');
      add('phone','tel',20,false,null,[Validators.pattern(/^[+]?[0-9]{7,15}$/)],'7–15 digits with optional +.');
      date('joinDate',today,'1000-01-01',today);
      states('memberStatus',['ACTIVE','INACTIVE']);
    } else if(this.kind==='book-copies'){
      title();
      add('accessionNumber','text',40);
      add('shelfLocation','text',80,false);
      states('copyStatus',initial('copyStatus')==='ISSUED'?['ISSUED']:['AVAILABLE','MAINTENANCE']);
      add('conditionNotes','text',500,false);
    } else if(this.kind==='loans'||this.fulfill){
      if(!this.row||this.fulfill){
        add('loanNumber','text',48);
        if(!this.fulfill)reader();
        select('copyId',d['book-copies'].filter(c=>c.copyStatus==='AVAILABLE'&&(!this.fulfill||c.bookId===initial('bookId')))
          .map(c=>({id:c.copyId,text:c.accessionNumber+' · '+display(d,c,'bookId')})));
        if(!this.fulfill)date('issueDate',today,'1000-01-01',today);
      }
      date('dueDate',end,this.fulfill?today:this.row?initial('issueDate'):'issueDate');
    } else {
      if(!this.row){title();reader();date('reservationDate',today,today,today)}
      date('expiryDate',end,this.row?today:'reservationDate');
    }
  }
  lookupIsbn(){
    const isbnCtrl=this.form.controls['isbn'];
    this.lookupNote='';this.lookupError='';
    isbnCtrl.markAsTouched();
    if(isbnCtrl.invalid||this.lookupBusy)return;
    const isbn=String(isbnCtrl.value??'').trim();
    this.lookupBusy=true;
    this.api.lookupBook(isbn).pipe(takeUntilDestroyed(this.destroy)).subscribe({
      next:found=>{
        this.lookupBusy=false;
        const patch:Record<string,any>={};
        for(const key of ['title','authorName','publisher','category','publicationYear'] as const){
          if(found[key]!==null && found[key]!==undefined)patch[key]=found[key];
        }
        this.form.patchValue(patch);
        this.lookupNote='Filled from Open Library. Review and save.';
      },
      error:(e:HttpErrorResponse)=>{
        this.lookupBusy=false;
        this.lookupError=e.error?.message||'Unable to reach Open Library API. Enter book details manually.';
      }
    });
  }
  submit(){
    this.form.markAllAsTouched();
    if(this.form.invalid||this.busy)return;
    if(this.row && 'memberStatus' in this.row && this.row.memberStatus==='ACTIVE'
       && this.form.value['memberStatus']==='INACTIVE'){
      this.confirm.open('Deactivate member?','New loans and reservations will be blocked.');
    }else this.send();
  }
  send(){
    const body=this.form.getRawValue();
    for(const key of Object.keys(body)) if(body[key]==='')body[key]=null;
    this.save.emit(body);
  }
}
