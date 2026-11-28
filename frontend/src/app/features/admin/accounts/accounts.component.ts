import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

interface UserRow {
  id: number;
  name: string;
  email: string;
  role: string;
  roleClass: string;
  phone: string;
  createdAt: string;
}

@Component({
  selector: 'app-admin-accounts',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 class="text-xl font-black text-gray-900">Gestion des utilisateurs</h2>
          <p class="text-xs text-gray-500">Clients, Chauffeurs et Administrateurs enregistrés</p>
        </div>
        <div class="flex items-center gap-2">
          <button 
            (click)="loadUsers()"
            class="px-3.5 py-2 bg-white border border-gray-200 text-gray-700 rounded-xl text-xs font-bold hover:bg-gray-50 shadow-sm flex items-center gap-1.5 transition">
            <i class="fa-solid fa-arrows-rotate" [ngClass]="{'animate-spin': loading}"></i>
            <span>Actualiser</span>
          </button>
        </div>
      </div>

      <!-- Filtres & Recherche -->
      <div class="bg-white p-4 rounded-3xl shadow-sm border border-gray-100 flex flex-col md:flex-row gap-3 items-center justify-between">
        <!-- Role Tabs -->
        <div class="flex items-center gap-1.5 overflow-x-auto w-full md:w-auto pb-1 md:pb-0 text-xs font-bold">
          <button 
            *ngFor="let r of roleFilters"
            (click)="selectedRole = r.value"
            [ngClass]="selectedRole === r.value ? 'bg-[#F5C518] text-[#1A1A1A] font-black' : 'bg-gray-100 text-gray-600 hover:bg-gray-200'"
            class="px-3 py-1.5 rounded-xl whitespace-nowrap transition">
            {{ r.label }} ({{ countByRole(r.value) }})
          </button>
        </div>

        <!-- Search Bar -->
        <div class="relative w-full md:w-64">
          <i class="fa-solid fa-magnifying-glass absolute left-3.5 top-3 text-gray-400 text-xs"></i>
          <input 
            type="text" 
            [(ngModel)]="searchQuery" 
            placeholder="Rechercher par nom, email, tél..." 
            class="w-full pl-9 pr-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-medium text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#F5C518]">
        </div>
      </div>

      <!-- Loading -->
      <div *ngIf="loading" class="flex items-center justify-center py-16">
        <div class="w-8 h-8 border-4 border-yellow-400 border-t-transparent rounded-full animate-spin"></div>
        <span class="ml-3 text-sm text-gray-500">Chargement des utilisateurs...</span>
      </div>

      <!-- Error -->
      <div *ngIf="error && !loading" class="bg-red-50 border border-red-200 rounded-2xl p-6 text-center">
        <p class="text-red-600 font-semibold text-sm">{{ error }}</p>
        <button (click)="loadUsers()" class="mt-3 px-4 py-2 bg-red-100 text-red-700 rounded-xl text-xs font-bold hover:bg-red-200">
          Réessayer
        </button>
      </div>

      <!-- Table -->
      <div *ngIf="!loading && !error" class="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-left border-collapse text-xs">
            <thead>
              <tr class="border-b border-gray-100 uppercase text-gray-400 bg-gray-50 font-extrabold text-[11px]">
                <th class="py-3.5 px-6">Nom</th>
                <th class="py-3.5 px-6">Email</th>
                <th class="py-3.5 px-6">Rôle</th>
                <th class="py-3.5 px-6">Téléphone</th>
                <th class="py-3.5 px-6">Inscrit le</th>
                <th class="py-3.5 px-6 text-right">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100">
              <tr *ngFor="let u of filteredUsers" class="hover:bg-gray-50 transition cursor-pointer" (click)="selectedUser = u">
                <td class="py-4 px-6 font-bold text-gray-900">
                  <div class="flex items-center gap-2.5">
                    <div class="w-7 h-7 rounded-full bg-gray-100 text-gray-700 flex items-center justify-center font-bold text-xs">
                      {{ u.name.charAt(0).toUpperCase() }}
                    </div>
                    <span>{{ u.name }}</span>
                  </div>
                </td>
                <td class="py-4 px-6 text-gray-600">{{ u.email }}</td>
                <td class="py-4 px-6">
                  <span [class]="u.roleClass" class="font-bold text-[10px] px-2.5 py-0.5 rounded-full uppercase">
                    {{ u.role }}
                  </span>
                </td>
                <td class="py-4 px-6 font-semibold text-gray-700">{{ u.phone || '—' }}</td>
                <td class="py-4 px-6 text-gray-400">{{ u.createdAt }}</td>
                <td class="py-4 px-6 text-right">
                  <div class="flex items-center justify-end gap-1.5">
                    <button (click)="selectedUser = u; $event.stopPropagation()" class="px-2.5 py-1 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-[10px] font-bold transition">
                      Détails
                    </button>
                    <button (click)="openResetPasswordModal(u); $event.stopPropagation()" class="px-2.5 py-1 bg-amber-50 hover:bg-amber-100 text-amber-700 rounded-lg text-[10px] font-bold transition flex items-center gap-1">
                      <i class="fa-solid fa-key"></i> Mot de passe
                    </button>
                    <button (click)="deleteUser(u); $event.stopPropagation()" class="px-2.5 py-1 bg-red-50 hover:bg-red-100 text-red-600 rounded-lg text-[10px] font-bold transition flex items-center gap-1">
                      <i class="fa-solid fa-trash-can"></i> Supprimer
                    </button>
                  </div>
                </td>
              </tr>
              <tr *ngIf="filteredUsers.length === 0">
                <td colspan="6" class="py-12 text-center text-gray-400 text-sm">
                  Aucun utilisateur trouvé pour ces critères.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Modal Détails Utilisateur -->
      <div *ngIf="selectedUser" class="fixed inset-0 bg-black/60 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4">
          <div class="flex justify-between items-start border-b border-gray-100 pb-3">
            <div>
              <span [class]="selectedUser.roleClass" class="text-[10px] font-extrabold uppercase px-2.5 py-0.5 rounded-full">
                Compte {{ selectedUser.role }}
              </span>
              <h3 class="text-base font-black text-gray-900 mt-1">{{ selectedUser.name }}</h3>
            </div>
            <button (click)="selectedUser = null" class="w-8 h-8 rounded-full bg-gray-100 text-gray-500 hover:bg-gray-200 flex items-center justify-center">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>

          <div class="space-y-2.5 text-xs">
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Identifiant système :</span>
              <span class="font-mono font-bold text-gray-800">#{{ selectedUser.id }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Adresse Email :</span>
              <span class="font-medium text-gray-800">{{ selectedUser.email }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Numéro de téléphone :</span>
              <span class="font-bold text-gray-800">{{ selectedUser.phone || 'Non renseigné' }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Date d'inscription :</span>
              <span class="font-medium text-gray-700">{{ selectedUser.createdAt }}</span>
            </div>
            <div class="flex justify-between py-1.5">
              <span class="text-gray-400 font-bold">Statut du compte :</span>
              <span class="font-bold text-green-600 uppercase flex items-center gap-1">
                <i class="fa-solid fa-circle-check"></i> Actif
              </span>
            </div>
          </div>

          <div class="pt-2 flex flex-wrap gap-2">
            <button (click)="openResetPasswordModal(selectedUser); selectedUser = null" class="py-2.5 px-3 bg-amber-50 hover:bg-amber-100 text-amber-700 font-bold rounded-xl text-xs transition flex items-center gap-1">
              <i class="fa-solid fa-key"></i> Réinitialiser mot de passe
            </button>
            <button (click)="deleteUser(selectedUser)" class="py-2.5 px-3 bg-red-50 hover:bg-red-100 text-red-600 font-bold rounded-xl text-xs transition flex items-center gap-1">
              <i class="fa-solid fa-trash-can"></i> Supprimer ce compte
            </button>
            <button (click)="selectedUser = null" class="flex-1 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold rounded-xl text-xs transition">
              Fermer
            </button>
          </div>
        </div>
      </div>

      <!-- Modal Réinitialisation Administrative du Mot de passe -->
      <div *ngIf="resetTargetUser" class="fixed inset-0 bg-black/60 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4">
          <div class="flex justify-between items-start border-b border-gray-100 pb-3">
            <div>
              <span class="text-[10px] font-extrabold uppercase text-amber-700 bg-amber-100 px-2.5 py-0.5 rounded-full">
                Assistance Administrateur
              </span>
              <h3 class="text-base font-black text-gray-900 mt-1">Réinitialiser le mot de passe</h3>
              <p class="text-xs text-gray-500">{{ resetTargetUser.name }} ({{ resetTargetUser.email }})</p>
            </div>
            <button (click)="resetTargetUser = null" class="w-8 h-8 rounded-full bg-gray-100 text-gray-500 hover:bg-gray-200 flex items-center justify-center">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>

          <!-- Message de confirmation après réinitialisation -->
          <div *ngIf="resetFeedback" class="p-3.5 bg-green-50 border border-green-200 rounded-2xl text-xs text-green-700 font-semibold space-y-1">
            <div class="flex items-center gap-1.5">
              <i class="fa-solid fa-circle-check text-green-600"></i>
              <span>{{ resetFeedback }}</span>
            </div>
            <p class="text-[11px] text-green-800">
              Nouveau mot de passe temporaire : <span class="font-mono font-bold bg-green-200/60 px-2 py-0.5 rounded">{{ resetPasswordValue }}</span>
            </p>
          </div>

          <div *ngIf="!resetFeedback" class="space-y-3">
            <div>
              <label class="block text-xs font-bold text-gray-700 uppercase mb-1">Nouveau mot de passe</label>
              <div class="flex gap-2">
                <input 
                  type="text" 
                  [(ngModel)]="resetPasswordValue" 
                  placeholder="Min. 6 caractères" 
                  class="flex-1 p-2.5 bg-gray-50 border border-gray-200 rounded-xl text-xs font-mono font-bold text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#F5C518]">
                <button 
                  type="button" 
                  (click)="generateRandomPassword()" 
                  class="px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-xl text-xs font-bold transition flex items-center gap-1">
                  <i class="fa-solid fa-dice"></i> Générer
                </button>
              </div>
              <p class="text-[10px] text-gray-400 mt-1">
                L'administrateur définit directement un nouveau mot de passe pour débloquer l'utilisateur.
              </p>
            </div>
          </div>

          <div class="pt-2 flex gap-2">
            <button 
              *ngIf="!resetFeedback" 
              (click)="submitAdminResetPassword()" 
              [disabled]="isResetting || !resetPasswordValue || resetPasswordValue.length < 6"
              class="flex-1 py-2.5 bg-[#F5C518] hover:bg-[#E5B50A] text-[#1A1A1A] font-bold rounded-xl text-xs transition disabled:opacity-50">
              <i *ngIf="isResetting" class="fa-solid fa-circle-notch fa-spin mr-1"></i>
              <span>{{ isResetting ? 'Application...' : 'Appliquer le mot de passe' }}</span>
            </button>
            <button (click)="resetTargetUser = null" class="flex-1 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold rounded-xl text-xs transition">
              {{ resetFeedback ? 'Fermer' : 'Annuler' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class AccountsComponent implements OnInit {
  users: UserRow[] = [];
  loading = false;
  error: string | null = null;
  selectedUser: UserRow | null = null;
  selectedRole: string = 'ALL';
  searchQuery: string = '';

  resetTargetUser: UserRow | null = null;
  resetPasswordValue: string = '';
  isResetting: boolean = false;
  resetFeedback: string | null = null;

  roleFilters = [
    { label: 'Tous', value: 'ALL' },
    { label: 'Clients', value: 'CUSTOMER' },
    { label: 'Chauffeurs', value: 'DRIVER' },
    { label: 'Administrateurs', value: 'ADMIN' }
  ];

  private readonly ROLE_CLASSES: Record<string, string> = {
    CUSTOMER: 'bg-blue-100 text-blue-700',
    DRIVER:   'bg-yellow-100 text-yellow-800',
    ADMIN:    'bg-purple-100 text-purple-700'
  };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading = true;
    this.error = null;

    const token = localStorage.getItem('mototaxi_token');
    const headers = token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : undefined;

    this.http.get<any>(`${environment.apiUrl}/admin/users?page=0&size=200`, headers ? { headers } : {}).subscribe({
      next: (response) => {
        const content = response?.content ?? response ?? [];
        this.users = (Array.isArray(content) ? content : []).map((u: any) => ({
          id: u.id,
          name: `${u.firstName || ''} ${u.lastName || ''}`.trim() || 'Inconnu',
          email: u.email,
          role: u.role,
          roleClass: this.ROLE_CLASSES[u.role] ?? 'bg-gray-100 text-gray-700',
          phone: u.phone,
          createdAt: u.createdAt ? new Date(u.createdAt).toLocaleDateString('fr-TN') : '—'
        }));
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur chargement utilisateurs:', err);
        this.error = 'Impossible de charger les utilisateurs. Vérifiez que le serveur est démarré.';
        this.loading = false;
      }
    });
  }

  get filteredUsers(): UserRow[] {
    return this.users.filter(u => {
      const matchRole = this.selectedRole === 'ALL' || u.role === this.selectedRole;
      if (!matchRole) return false;

      if (!this.searchQuery.trim()) return true;
      const q = this.searchQuery.toLowerCase();
      return (
        u.name.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q) ||
        (u.phone && u.phone.toLowerCase().includes(q))
      );
    });
  }

  countByRole(role: string): number {
    if (role === 'ALL') return this.users.length;
    return this.users.filter(u => u.role === role).length;
  }

  deleteUser(u: UserRow): void {
    if (!confirm(`Supprimer définitivement l'utilisateur ${u.name} (#${u.id}) de la base de données ? Cette action effacera également toutes ses données associées.`)) {
      return;
    }
    const token = localStorage.getItem('mototaxi_token');
    const headers = token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : undefined;

    this.http.delete(`${environment.apiUrl}/admin/users/${u.id}`, headers ? { headers } : {}).subscribe({
      next: () => {
        this.users = this.users.filter(user => user.id !== u.id);
        if (this.selectedUser?.id === u.id) {
          this.selectedUser = null;
        }
      },
      error: (err) => {
        console.error('Erreur suppression utilisateur:', err);
        alert('Erreur lors de la suppression de l\'utilisateur dans la base de données.');
      }
    });
  }

  openResetPasswordModal(user: UserRow): void {
    this.resetTargetUser = user;
    this.resetFeedback = null;
    this.generateRandomPassword();
  }

  generateRandomPassword(): void {
    const randomSuffix = Math.floor(1000 + Math.random() * 9000);
    this.resetPasswordValue = `MotoTaxi@${randomSuffix}`;
  }

  submitAdminResetPassword(): void {
    if (!this.resetTargetUser || !this.resetPasswordValue || this.resetPasswordValue.length < 6) return;

    this.isResetting = true;
    this.resetFeedback = null;

    const token = localStorage.getItem('mototaxi_token');
    const headers = token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : undefined;

    const payload = { newPassword: this.resetPasswordValue };

    this.http.post<any>(`${environment.apiUrl}/admin/users/${this.resetTargetUser.id}/reset-password`, payload, headers ? { headers } : {}).subscribe({
      next: (res) => {
        this.isResetting = false;
        this.resetFeedback = res?.message || 'Mot de passe réinitialisé avec succès.';
      },
      error: (err) => {
        this.isResetting = false;
        console.error('Erreur réinitialisation:', err);
        alert(err.error?.message || 'Erreur lors de la réinitialisation du mot de passe.');
      }
    });
  }
}
