import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TopNavbar } from './top-navbar';

describe('TopNavbar', () => {
  let component: TopNavbar;
  let fixture: ComponentFixture<TopNavbar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopNavbar],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(TopNavbar);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
