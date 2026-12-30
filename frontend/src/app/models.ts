export interface Book {
  bookId: number;
  isbn: string;
  title: string;
  authorName: string;
  publisher: string | null;
  category: string | null;
  publicationYear: number | null;
}

export interface BookLookup {
  isbn: string;
  title: string | null;
  authorName: string | null;
  publisher: string | null;
  category: string | null;
  publicationYear: number | null;
  source: string;
}

export interface Member {
  memberId: number;
  membershipNumber: string;
  fullName: string;
  email: string;
  phone: string | null;
  joinDate: string;
  memberStatus: 'ACTIVE' | 'INACTIVE';
}

export interface BookCopy {
  copyId: number;
  bookId: number;
  accessionNumber: string;
  shelfLocation: string | null;
  copyStatus: 'AVAILABLE' | 'ISSUED' | 'MAINTENANCE';
  conditionNotes: string | null;
}

export interface Loan {
  loanId: number;
  loanNumber: string;
  copyId: number;
  memberId: number;
  issueDate: string;
  dueDate: string;
  returnDate: string | null;
  loanStatus: 'ACTIVE' | 'RETURNED' | 'OVERDUE';
}

export interface Reservation {
  reservationId: number;
  bookId: number;
  memberId: number;
  reservationDate: string;
  expiryDate: string;
  reservationStatus: 'ACTIVE' | 'FULFILLED' | 'CANCELLED' | 'EXPIRED';
}

export interface Dashboard {
  today: string;
  availableCopies: number;
  activeLoans: number;
  overdueLoans: number;
  availability: {bookId:number;title:string;total:number;available:number}[];
  overdue: Loan[];
  copyStatuses: Record<string,number>;
  loanStatuses: Record<string,number>;
}
export interface Resources {
  books:Book;
  members:Member;
  'book-copies':BookCopy;
  loans:Loan;
  reservations:Reservation;
}
export type Kind=keyof Resources;
export type Row=Resources[Kind];
export type Issue=Pick<Loan,'copyId'|'memberId'|'loanNumber'|'issueDate'|'dueDate'>;
export type Create={
  books:Omit<Book,'bookId'>;
  members:Omit<Member,'memberId'>;
  'book-copies':Omit<BookCopy,'copyId'>;
  loans:Issue;
  reservations:Pick<Reservation,'bookId'|'memberId'|'reservationDate'|'expiryDate'>;
};
export type Update=Omit<Create,'loans'|'reservations'> & {
  loans:Pick<Loan,'dueDate'>;
  reservations:Pick<Reservation,'expiryDate'>;
};
export interface ApiError {status:number;message:string;fields:Record<string,string>}
export const value=(row:object,key:string):any=>Reflect.get(row,key);

