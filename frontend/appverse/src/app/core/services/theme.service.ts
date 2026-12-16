import { DOCUMENT } from '@angular/common';
import { computed, inject, Injectable, signal } from '@angular/core';

export type ThemePreference = 'system' | 'light' | 'dark';

const STORAGE_KEY = 'appverse-theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);
  private readonly preferenceState = signal<ThemePreference>(this.readPreference());
  private readonly systemDarkState = signal(this.readSystemPreference());
  readonly preference = this.preferenceState.asReadonly();
  readonly isDark = computed(() => {
    const preference = this.preferenceState();
    return preference === 'dark' || (preference === 'system' && this.systemDarkState());
  });
  private mediaQuery: MediaQueryList | null = null;
  private readonly onSystemThemeChange = (event: MediaQueryListEvent) => {
    this.systemDarkState.set(event.matches);
    this.applyTheme();
  };

  constructor() {
    this.applyTheme();
    if (typeof window !== 'undefined' && window.matchMedia) {
      this.mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
      this.systemDarkState.set(this.mediaQuery.matches);
      this.mediaQuery.addEventListener?.('change', this.onSystemThemeChange);
      this.applyTheme();
    }
  }

  private readSystemPreference(): boolean {
    return typeof window !== 'undefined' && !!window.matchMedia?.('(prefers-color-scheme: dark)').matches;
  }

  setPreference(preference: ThemePreference): void {
    this.preferenceState.set(preference);
    try {
      if (preference === 'system') localStorage.removeItem(STORAGE_KEY);
      else localStorage.setItem(STORAGE_KEY, preference);
    } catch { /* Storage can be unavailable in private browsing. */ }
    this.applyTheme();
  }

  private readPreference(): ThemePreference {
    try {
      const value = typeof localStorage === 'undefined' ? null : localStorage.getItem(STORAGE_KEY);
      return value === 'light' || value === 'dark' ? value : 'system';
    } catch {
      return 'system';
    }
  }

  private applyTheme(): void {
    this.document.documentElement.setAttribute('data-theme', this.isDark() ? 'dark' : 'light');
    this.document.documentElement.style.colorScheme = this.isDark() ? 'dark' : 'light';
  }
}
