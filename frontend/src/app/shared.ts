import {Component,Input,Output,EventEmitter,ViewChild,ElementRef} from '@angular/core';
import {RouterLink,RouterLinkActive} from '@angular/router';
import {ReactiveFormsModule,FormControl} from '@angular/forms';
import {Kind,Row,value} from './models';
import {keys,sections,label,display} from './config';
import {Snapshot} from './api';

@Component({selector:'desk-nav',imports:[RouterLink,RouterLinkActive],template:`
  <header><div class="frame"><a class="brand" routerLink="/"><span aria-hidden="true">▥</span> Stacks</a>
  <nav aria-label="Library"><a routerLink="/dashboard" routerLinkActive="here">Dashboard</a>
  @for(k of keys;track k){<a [routerLink]="['/',k]" routerLinkActive="here">{{sections[k].title}}</a>}
  </nav></div></header>`})
export class Navigation {keys=keys; sections=sections}

@Component({selector:'desk-badge',template:`<span [class]="'pill '+state">{{state}}</span>`})
export class Badge {@Input({required:true}) state!:string}

@Component({selector:'desk-table',imports:[RouterLink,ReactiveFormsModule,Badge],template:`
<section class="panel">
  <div class="tools">
    <input class="form-control" type="search" [formControl]="search" [placeholder]="'Search '+section.title.toLowerCase()" aria-label="Search records">
    @if(section.states.length){
      <select [formControl]="status" class="form-select" aria-label="Filter status">
        <option value="">All statuses</option>
        @for(s of section.states;track s){<option>{{s}}</option>}
      </select>
    }
    <small>{{filtered.length}} records</small>
  </div>
  <div class="table-responsive"><table class="table align-middle">
    <thead><tr>@for(c of section.cols;track c){<th>{{label(c)}}</th>}<th>Details</th></tr></thead>
    <tbody>@for(row of filtered;track value(row,section.id)){
      <tr>@for(c of section.cols;track c){
        <td>@if(c.endsWith('Status')){<desk-badge [state]="value(row,c)"/>}
          @else{ {{display(data,row,c)}} }</td>
      }<td><a [routerLink]="['/',kind,value(row,section.id)]">View →</a></td></tr>
    } @empty {<tr><td [attr.colspan]="section.cols.length+1">No matching records.</td></tr>}</tbody>
  </table></div>
</section>`})
export class DataTable {
  @Input({required:true}) kind!:Kind;
  @Input({required:true}) rows!:Row[];
  @Input({required:true}) data!:Snapshot;
  search=new FormControl('',{nonNullable:true});
  status=new FormControl('',{nonNullable:true});
  label=label; display=display; value=value;
  get section(){return sections[this.kind]}
  get filtered(){
    const q=this.search.value.trim().toLowerCase();
    return this.rows.filter(r=>(!this.status.value||this.section.cols.some(c=>c.endsWith('Status')&&value(r,c)===this.status.value))
      && Object.keys(r).some(c=>display(this.data,r,c).toLowerCase().includes(q)));
  }
}

@Component({selector:'desk-confirm',imports:[ReactiveFormsModule],template:`
<dialog #box aria-labelledby="confirmTitle">
  <h2 id="confirmTitle">{{title}}</h2><p>{{message}}</p>
  @if(returning){<label class="mb-4"><input type="checkbox" [formControl]="damaged"> Damaged · send to maintenance</label>}
  <div class="actions"><button class="btn btn-outline-secondary" (click)="box.close()">Go back</button>
  <button class="btn btn-primary" (click)="box.close();accepted.emit(damaged.value)">Confirm</button></div>
</dialog>`})
export class Confirm {
  @ViewChild('box') box!:ElementRef<HTMLDialogElement>;
  @Output() accepted=new EventEmitter<boolean>();
  title='';message='';returning=false;
  damaged=new FormControl(false,{nonNullable:true});
  open(title:string,message:string,returning=false){
    this.title=title;this.message=message;this.returning=returning;
    this.damaged.reset();this.box.nativeElement.showModal();
  }
}
