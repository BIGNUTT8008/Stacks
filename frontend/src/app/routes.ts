import {Routes} from '@angular/router';
import {keys} from './config';
import {Desk} from './desk';

export const routes:Routes=[
  {path:'',pathMatch:'full',redirectTo:'dashboard'},
  {path:'dashboard',component:Desk,data:{mode:'dashboard'}},
  {path:'loans/overdue',component:Desk,data:{kind:'loans',mode:'overdue'}},
  {path:'reservations/:id/fulfill',component:Desk,data:{kind:'reservations',mode:'fulfill'}},
  ...keys.flatMap(kind=>[
    {path:kind,component:Desk,data:{kind,mode:'list'}},
    {path:kind+'/new',component:Desk,data:{kind,mode:'new'}},
    {path:kind+'/:id/edit',component:Desk,data:{kind,mode:'edit'}},
    {path:kind+'/:id',component:Desk,data:{kind,mode:'detail'}}
  ]),
  {path:'**',redirectTo:'dashboard'}
];
