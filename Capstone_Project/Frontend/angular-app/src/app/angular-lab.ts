import {Component,Input,Output,EventEmitter,OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
interface Demo{ name:string;department:string;salary:number }
@Component({selector:'lab-card',standalone:true,imports:[CommonModule],template:`<section class="card" [ngClass]="{selected:selected}"><h3>{{employee.name|uppercase}}</h3><p>{{employee.department|lowercase}} · {{employee.salary|currency:'INR'}}</p><button (click)="picked.emit(employee)">Select</button></section>`})
export class LabCard implements OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy{
 @Input({required:true}) employee!:Demo;
 @Input() selected=false;
 @Output() picked=new EventEmitter<Demo>();
 ngOnChanges(){console.info('ngOnChanges')} ngOnInit(){console.info('ngOnInit')} ngDoCheck(){console.debug('ngDoCheck')} ngAfterContentInit(){console.info('ngAfterContentInit')} ngAfterContentChecked(){console.debug('ngAfterContentChecked')} ngAfterViewInit(){console.info('ngAfterViewInit')} ngAfterViewChecked(){console.debug('ngAfterViewChecked')} ngOnDestroy(){console.info('ngOnDestroy')}
}
@Component({standalone:true,imports:[CommonModule,FormsModule,LabCard],template:`
<h1>Angular learning lab</h1><p>Fictional employee data. Open the browser console to see lifecycle hooks.</p>
<label>Filter department <select [(ngModel)]="filter"><option value="">All</option><option value="IT">IT</option><option value="HR">HR</option></select></label>
@switch(filter){@case('IT'){<p>Engineering team</p>}@case('HR'){<p>People team</p>}@default{<p>All teams</p>}}
<p>Today: {{today|date:'mediumDate'}} · Records: {{employees.length|number:'1.0-0'}}</p>
@for(employee of matches;track employee.name){<lab-card [employee]="employee" [selected]="selected===employee" (picked)="selected=$event"></lab-card>}
@if(selected){<p [ngStyle]="{color:'teal'}">Selected: {{selected.name}}</p>}
<form #entry="ngForm" (ngSubmit)="add()"><h2>Template-driven exercise</h2><label>Name <input required minlength="2" name="name" [(ngModel)]="name"></label><label>Department <input required pattern="[A-Za-z ]+" name="department" [(ngModel)]="department"></label><label>Sample salary <input required type="number" min="0" max="10000000" name="salary" [(ngModel)]="salary"></label><button [disabled]="entry.invalid">Add sample</button></form>`})
export class AngularLab{
 today=new Date();filter='';selected?:Demo;name='';department='';salary=0;employees:Demo[]=[{name:'Asha Demo',department:'IT',salary:30000},{name:'Ravi Demo',department:'HR',salary:35000}];
 get matches(){return this.employees.filter(e=>!this.filter||e.department===this.filter)}
 add(){this.employees=[...this.employees,{name:this.name,department:this.department,salary:this.salary}];this.name='';this.department='';this.salary=0}
}
