import {Kind,Row,value} from './models';
import {Snapshot} from './api';

export interface Section {
  title:string; noun:string; action:string; id:string; cols:string[]; states:string[];
}
export const sections:Record<Kind,Section>={
  books:{title:'Catalogue',noun:'Book',action:'Add book',id:'bookId',
    cols:['title','authorName','isbn','category','publicationYear'],states:[]},
  'book-copies':{title:'Inventory',noun:'Copy',action:'Add copy',id:'copyId',
    cols:['accessionNumber','bookId','shelfLocation','copyStatus'],states:['AVAILABLE','ISSUED','MAINTENANCE']},
  members:{title:'Members',noun:'Member',action:'Register member',id:'memberId',
    cols:['fullName','membershipNumber','email','memberStatus'],states:['ACTIVE','INACTIVE']},
  loans:{title:'Loans',noun:'Loan',action:'Issue copy',id:'loanId',
    cols:['loanNumber','copyId','memberId','dueDate','loanStatus'],states:['ACTIVE','OVERDUE','RETURNED']},
  reservations:{title:'Reservations',noun:'Reservation',action:'Reserve title',id:'reservationId',
    cols:['reservationId','bookId','memberId','reservationDate','expiryDate','reservationStatus'],
    states:['ACTIVE','CANCELLED','EXPIRED','FULFILLED']}
};
export const keys=Object.keys(sections) as Kind[];
export function label(k:string):string {
  const names:Record<string,string>={isbn:'ISBN',memberId:'Member',copyId:'Copy',bookId:'Title',
    reservationId:'Request',loanId:'Loan ID',authorName:'Author'};
  return names[k]??(k[0].toUpperCase()+k.slice(1).replace(/[A-Z]/g,c=>' '+c.toLowerCase()));
}
export function display(data:Snapshot,row:Row,key:string):string {
  const v=value(row,key);
  if(key==='bookId' && !('isbn' in row)) return data.books.find(b=>b.bookId===v)?.title??'#'+v;
  if(key==='memberId' && !('email' in row)) return data.members.find(m=>m.memberId===v)?.fullName??'#'+v;
  if(key==='copyId' && !('accessionNumber' in row)) return data['book-copies'].find(c=>c.copyId===v)?.accessionNumber??'#'+v;
  return String(v??'—');
}
