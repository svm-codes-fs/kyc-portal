import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SideMenu } from '../side-menu/side-menu';
import { TopNavbar } from '../top-navbar/top-navbar';
@Component({
  selector: 'app-page-layout',
  standalone: true,
  imports: [RouterOutlet,
    SideMenu,
    TopNavbar],
  templateUrl: './page-layout.html',
  styleUrl: './page-layout.css',
})
export class PageLayout {}
