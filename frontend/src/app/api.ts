import {Injectable,inject} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {forkJoin} from 'rxjs';
import {Resources,Kind,Create,Update,Dashboard,Loan,Reservation,Issue,BookLookup} from './models';

@Injectable({providedIn:'root'})
export class Api {
  private http=inject(HttpClient);
  private url='http://127.0.0.1:8080/api/';
  list<K extends Kind>(k:K,params:Record<string,number|string>={}) {
    return this.http.get<Resources[K][]>(this.url+k,{params});
  }
  get<K extends Kind>(k:K,id:number) {
    return this.http.get<Resources[K]>(this.url+k+'/'+id);
  }
  create<K extends Kind>(k:K,body:Create[K]) {
    return this.http.post<Resources[K]>(this.url+(k==='loans'?'loans/issue':k),body);
  }
  update<K extends Kind>(k:K,id:number,body:Update[K]) {
    return this.http.put<Resources[K]>(this.url+k+'/'+id,body);
  }
  remove(k:Kind,id:number) {return this.http.delete<void>(this.url+k+'/'+id)}
  giveBack(id:number,damaged:boolean) {
    return this.http.put<Loan>(this.url+'loans/'+id+'/return',{damaged});
  }
  cancel(id:number) {return this.http.put<Reservation>(this.url+'reservations/'+id+'/cancel',{})}
  fulfill(id:number,body:Pick<Issue,'loanNumber'|'copyId'|'dueDate'>) {
    return this.http.put<Loan>(this.url+'reservations/'+id+'/fulfill',body);
  }
  dashboard(){return this.http.get<Dashboard>(this.url+'dashboard')}
  lookupBook(isbn:string){return this.http.get<BookLookup>(this.url+'books/lookup/'+encodeURIComponent(isbn))}
  overdue(){return this.http.get<Loan[]>(this.url+'loans/overdue')}
  snapshot(){
    return forkJoin({books:this.list('books'),members:this.list('members'),
      'book-copies':this.list('book-copies'),loans:this.list('loans'),
      reservations:this.list('reservations'),dashboard:this.dashboard()});
  }
}
export type Snapshot=ReturnType<Api['snapshot']> extends import('rxjs').Observable<infer S>?S:never;
