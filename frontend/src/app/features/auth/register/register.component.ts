import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { Role } from '../../../core/models/user.model';
import { LogoComponent } from '../../../shared/components/logo/logo.component';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterModule, LogoComponent],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent {
  registerForm: FormGroup;
  selectedRole: 'CUSTOMER' | 'DRIVER' = 'CUSTOMER';
  isLoading = false;
  isDriverSubmitted = false;
  errorMessage = '';

  idCardPreview: string | null = null;
  licensePreview: string | null = null;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.registerForm = this.fb.group({
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      vehicleType: ['MOTO'],
      vehiclePlate: [''],
      idCardPhoto: [''],
      licensePhoto: ['']
    });
  }

  selectRole(role: 'CUSTOMER' | 'DRIVER') {
    this.selectedRole = role;
    if (role === 'DRIVER') {
      this.registerForm.get('vehiclePlate')?.setValidators([Validators.required]);
      this.registerForm.get('idCardPhoto')?.setValidators([Validators.required]);
      this.registerForm.get('licensePhoto')?.setValidators([Validators.required]);
    } else {
      this.registerForm.get('vehiclePlate')?.clearValidators();
      this.registerForm.get('idCardPhoto')?.clearValidators();
      this.registerForm.get('licensePhoto')?.clearValidators();
    }
    this.registerForm.get('vehiclePlate')?.updateValueAndValidity();
    this.registerForm.get('idCardPhoto')?.updateValueAndValidity();
    this.registerForm.get('licensePhoto')?.updateValueAndValidity();
  }

  onFileSelected(event: Event, type: 'idCard' | 'license'): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;
    const file = input.files[0];
    if (!file.type.startsWith('image/')) {
      this.errorMessage = 'Veuillez sélectionner un fichier image valide (JPG, PNG).';
      return;
    }
    if (file.size > 15 * 1024 * 1024) {
      this.errorMessage = 'La taille du fichier ne doit pas dépasser 15 Mo.';
      return;
    }

    this.compressImage(file, 1200, 0.8).then(base64 => {
      if (type === 'idCard') {
        this.idCardPreview = base64;
        this.registerForm.patchValue({ idCardPhoto: base64 });
        this.registerForm.get('idCardPhoto')?.markAsTouched();
      } else {
        this.licensePreview = base64;
        this.registerForm.patchValue({ licensePhoto: base64 });
        this.registerForm.get('licensePhoto')?.markAsTouched();
      }
      this.errorMessage = '';
    }).catch(err => {
      console.error('Erreur compression image:', err);
      this.errorMessage = 'Erreur lors du traitement de l\'image.';
    });
  }

  private compressImage(file: File, maxWidth: number = 1200, quality: number = 0.8): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = (e: any) => {
        const img = new Image();
        img.onload = () => {
          let width = img.width;
          let height = img.height;

          if (width > maxWidth || height > maxWidth) {
            if (width > height) {
              height = Math.round((height * maxWidth) / width);
              width = maxWidth;
            } else {
              width = Math.round((width * maxWidth) / height);
              height = maxWidth;
            }
          }

          const canvas = document.createElement('canvas');
          canvas.width = width;
          canvas.height = height;

          const ctx = canvas.getContext('2d');
          if (!ctx) {
            resolve(e.target.result as string);
            return;
          }

          ctx.drawImage(img, 0, 0, width, height);
          const compressed = canvas.toDataURL('image/jpeg', quality);
          resolve(compressed);
        };
        img.onerror = () => resolve(e.target.result as string);
        img.src = e.target.result;
      };
      reader.onerror = (err) => reject(err);
      reader.readAsDataURL(file);
    });
  }

  removePhoto(type: 'idCard' | 'license', event: MouseEvent): void {
    event.stopPropagation();
    if (type === 'idCard') {
      this.idCardPreview = null;
      this.registerForm.patchValue({ idCardPhoto: '' });
    } else {
      this.licensePreview = null;
      this.registerForm.patchValue({ licensePhoto: '' });
    }
  }

  onSubmit() {
    if (this.registerForm.invalid) return;

    this.isLoading = true;
    this.errorMessage = '';

    if (this.selectedRole === 'CUSTOMER') {
      const data = {
        firstName: this.registerForm.value.firstName,
        lastName: this.registerForm.value.lastName,
        email: this.registerForm.value.email,
        phone: this.registerForm.value.phone,
        password: this.registerForm.value.password,
        role: 'CUSTOMER' as Role
      };
      this.authService.register(data).subscribe({
        next: () => {
          this.isLoading = false;
          this.router.navigate(['/client']);
        },
        error: (err) => {
          this.isLoading = false;
          this.errorMessage = err.error?.message || 'Erreur lors de l’inscription.';
        }
      });
    } else {
      this.authService.registerDriver(this.registerForm.value).subscribe({
        next: () => {
          this.isLoading = false;
          this.isDriverSubmitted = true;
        },
        error: (err) => {
          this.isLoading = false;
          this.errorMessage = err.error?.message || 'Erreur lors de l’inscription chauffeur.';
        }
      });
    }
  }
}
