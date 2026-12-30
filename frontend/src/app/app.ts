import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {Navigation} from './shared';

@Component({selector:'library-root',imports:[Navigation,RouterOutlet],
 template:'<desk-nav/><main class="frame"><router-outlet/></main>'})
export class App {}
