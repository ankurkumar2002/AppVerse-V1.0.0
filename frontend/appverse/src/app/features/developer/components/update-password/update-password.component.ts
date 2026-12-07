import { Component } from '@angular/core';
import { MessageResponse } from '../../models/MessageResponse';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { DeveloperService } from '../../services/developer.service';
import { NotificationService } from '../../../user/services/notificationService/NotificationService';
import { passwordMatchValidator } from '../../../shared/passwordMatchValidator';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-update-password',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule
  ],
  templateUrl: './update-password.component.html',
  styleUrl: './update-password.component.scss'
})
export class UpdatePasswordComponent {

  response?: MessageResponse;

  passwordForm!: FormGroup;
  showPasswordConfirmation = false;
  isSaving = false;

  constructor(
    private fb: FormBuilder,
    private notificationService: NotificationService,
    private developerService: DeveloperService
  ) { }


  ngOnInit(): void {

    this.passwordForm = this.fb.group({

      currentPassword: [
        '',
        Validators.required
      ],

      newPassword: [
        '',
        Validators.required
      ],

      confirmPassword: [
        '',
        Validators.required
      ]

    }, {
      validators: passwordMatchValidator()
    });

  }


  updatePassword(): void {

    if (this.passwordForm.invalid) {

      this.passwordForm.markAllAsTouched();

      return;
    }

    this.showPasswordConfirmation = true;
  }

  cancelPasswordUpdate(): void {
    this.showPasswordConfirmation = false;
  }

  confirmPasswordUpdate(): void {
    this.showPasswordConfirmation = false;
    this.isSaving = true;
    const payload = this.passwordForm.value;


    this.developerService
      .updateDeveloperPassword(payload)
      .subscribe({

        next: response => {
          this.isSaving = false;

          this.notificationService.success(
            response?.message ?? 'Password updated successfully! Please log in again.'
          );
          this.passwordForm.reset();

        },

        error: error => {
          this.isSaving = false;

          const message =
            error?.error?.message ??
            'Something went wrong while updating your password.';

          this.notificationService.error(
            message
          );

        }

      });

  }

}
