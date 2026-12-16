import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { ThemePreference, ThemeService } from '../../core/services/theme.service';

@Component({
  selector: 'app-theme-control',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatMenuModule],
  template: `
    <button mat-button class="theme-control" [matMenuTriggerFor]="themeMenu" aria-label="Theme settings">
      <mat-icon>{{ theme.isDark() ? 'dark_mode' : 'light_mode' }}</mat-icon>
      <span>Theme</span>
    </button>
    <mat-menu #themeMenu="matMenu">
      <button mat-menu-item (click)="set('system')"><mat-icon>settings_suggest</mat-icon><span>System default</span><mat-icon *ngIf="theme.preference() === 'system'">check</mat-icon></button>
      <button mat-menu-item (click)="set('light')"><mat-icon>light_mode</mat-icon><span>Light</span><mat-icon *ngIf="theme.preference() === 'light'">check</mat-icon></button>
      <button mat-menu-item (click)="set('dark')"><mat-icon>dark_mode</mat-icon><span>Dark</span><mat-icon *ngIf="theme.preference() === 'dark'">check</mat-icon></button>
    </mat-menu>
  `,
  styles: [`
    :host { display: inline-flex; }
    .theme-control { color: var(--app-text-secondary); border-radius: 8px; }
    .theme-control mat-icon { margin-right: 4px; }
  `]
})
export class ThemeControlComponent {
  readonly theme = inject(ThemeService);
  set(preference: ThemePreference): void { this.theme.setPreference(preference); }
}
