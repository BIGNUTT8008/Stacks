import {Component,inject,ViewChild,DestroyRef} from '@angular/core';
import {ActivatedRoute,RouterLink,Router} from '@angular/router';
import {DatePipe,KeyValuePipe} from '@angular/common';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {HttpErrorResponse} from '@angular/common/http';
import {Observable,forkJoin,of} from 'rxjs';
import {Api,Snapshot} from './api';
import {Kind,Row,ApiError,value,Loan,Create,Update} from './models';
import {sections,label,display} from './config';
import {Badge,Confirm,DataTable} from './shared';
import {Editor} from './editor';

@Component({selector:'desk-page',imports:[DatePipe,KeyValuePipe,RouterLink,Badge,Confirm,DataTable,Editor],
  templateUrl:'./desk.html'})
export class Desk {
  private api=inject(Api);
  private route=inject(ActivatedRoute);
  private router=inject(Router);
  private destroy=inject(DestroyRef);
  @ViewChild('confirm') confirm!:Confirm;
  kind:Kind=this.route.snapshot.data['kind']??'books';
  mode:string=this.route.snapshot.data['mode'];
  section=sections[this.kind];
  id=0;
  data?:Snapshot;
  row?:Row;
  late:Loan[]=[];
  error?:ApiError;
  loading=true;
  busy=false;
  action='';
  notice=this.router.getCurrentNavigation()?.extras.state?.["notice"]||'';
  label=label;display=display;value=value;keys=Object.keys;
  get title(){
    if(this.mode==='overdue')return 'Overdue loans';
    if(this.mode==='fulfill')return 'Fulfill reservation';
    if(this.mode==='edit')return 'Edit '+this.section.noun.toLowerCase();
    if(this.mode==='new')return this.section.action;
    if(this.row)return this.section.noun+' details';
    return this.section.title;
  }
  constructor(){
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe(p=>{
      this.id=Number(p.get('id'));this.load();
    });
  }
  load(){
    this.loading=true;this.data=undefined;this.row=undefined;this.error=undefined;
    const detail=this.route.snapshot.paramMap.has('id');
    forkJoin({data:this.api.snapshot(),row:detail?this.api.get(this.kind,this.id):of(undefined),
      late:this.mode==='overdue'?this.api.overdue():of([] as Loan[])})
      .pipe(takeUntilDestroyed(this.destroy)).subscribe({
        next:r=>{this.data=r.data;this.row=r.row;this.late=r.late;this.loading=false},
        error:e=>this.fail(e)
      });
  }
  fail(e:HttpErrorResponse){
    this.loading=this.busy=false;
    this.notice='';
    this.error=e.error?.message?e.error:{status:e.status,message:'Unable to reach the library API. Check Spring Boot and retry.',fields:{}};
    window.scrollTo(0,0);
  }
  get historyCopies(){return this.data!['book-copies'].filter(c=>c.bookId===this.id)}
  get historyLoans(){return this.data!.loans.filter(l=>this.kind==='members'?l.memberId===this.id:l.copyId===this.id)}
  get historyRequests(){return this.data!.reservations.filter(r=>this.kind==='members'?r.memberId===this.id:r.bookId===this.id)}
  get editable(){return this.row && (!('loanStatus' in this.row)||!this.row.returnDate)
    && (!('reservationStatus' in this.row)||this.row.reservationStatus==='ACTIVE')}
  save(body:Record<string,any>){
    if(this.mode==='fulfill'){
      this.run(this.api.fulfill(this.id,body as Pick<Loan,'loanNumber'|'copyId'|'dueDate'>),'loans','Reservation fulfilled and copy issued.');
    } else if(this.mode==='edit'){
      this.run(this.api.update(this.kind,this.id,body as Update[Kind]),this.kind,'Changes saved.');
    } else this.run(this.api.create(this.kind,body as Create[Kind]),this.kind,'Record created.');
  }
  ask(action:string){
    this.action=action;
    this.confirm.open(action+'?',({
      Delete:'This permanently removes an unreferenced record.',
      Deactivate:'This member will no longer be able to borrow or reserve titles.',
      'Cancel reservation':'The member will leave the queue. History will remain.',
      'Return copy':'The copy becomes available unless marked damaged.'
    } as Record<string,string>)[action],action==='Return copy');
  }
  confirmed(damaged:boolean){
    if(this.action==='Delete')this.run(this.api.remove(this.kind,this.id),this.kind,'Record deleted.');
    if(this.action==='Return copy')this.run(this.api.giveBack(this.id,damaged),'loans',damaged?'Returned for maintenance.':'Copy returned.');
    if(this.action==='Cancel reservation')this.run(this.api.cancel(this.id),'reservations','Reservation cancelled.');
    if(this.action==='Deactivate' && this.row && 'membershipNumber' in this.row){
      const {memberId,...body}=this.row;
      this.run(this.api.update('members',memberId,{...body,memberStatus:'INACTIVE'}),'members','Member deactivated.');
    }
  }
  run(request:Observable<Row|void>,kind:Kind,notice:string){
    this.busy=true;this.error=undefined;
    request.pipe(takeUntilDestroyed(this.destroy)).subscribe({
      next:r=>{
        this.busy=false;
        const path=r?['/',kind,value(r,sections[kind].id)]:['/',kind];
        if(r&&this.mode==='detail'){this.notice=notice;this.load()}
        else this.router.navigate(path,{state:{notice}});
      },error:e=>this.fail(e)
    });
  }
}
