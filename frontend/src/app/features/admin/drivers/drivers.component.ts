import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { DriverService } from '../../../core/services/driver.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-admin-drivers',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="space-y-6">
      <div class="flex justify-between items-center">
        <div>
          <h2 class="text-xl font-black text-gray-900">Gestion des chauffeurs</h2>
          <p class="text-xs text-gray-500">Chauffeurs enregistrés dans la flotte MotoTaxi</p>
        </div>
        <span class="text-xs font-bold text-gray-400">{{ drivers.length }} chauffeur(s)</span>
      </div>

      <!-- Loading -->
      <div *ngIf="loading" class="flex items-center justify-center py-16">
        <div class="w-8 h-8 border-4 border-yellow-400 border-t-transparent rounded-full animate-spin"></div>
        <span class="ml-3 text-sm text-gray-500">Chargement des chauffeurs...</span>
      </div>

      <!-- Error -->
      <div *ngIf="error && !loading" class="bg-red-50 border border-red-200 rounded-2xl p-6 text-center">
        <p class="text-red-600 font-semibold text-sm">{{ error }}</p>
        <button (click)="loadDrivers()" class="mt-3 px-4 py-2 bg-red-100 text-red-700 rounded-xl text-xs font-bold hover:bg-red-200">
          Réessayer
        </button>
      </div>

      <!-- Table -->
      <div *ngIf="!loading && !error" class="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-left border-collapse text-xs">
            <thead>
              <tr class="border-b border-gray-100 uppercase text-gray-400 bg-gray-50 font-extrabold text-[11px]">
                <th class="py-3 px-6">Chauffeur</th>
                <th class="py-3 px-6">Téléphone</th>
                <th class="py-3 px-6">Véhicule</th>
                <th class="py-3 px-6">Matricule</th>
                <th class="py-3 px-6">Gains Totaux</th>
                <th class="py-3 px-6">Statut</th>
                <th class="py-3 px-6">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100">
              <tr *ngFor="let d of drivers" class="hover:bg-gray-50">
                <td class="py-4 px-6 font-bold text-gray-900">{{ d.name }}</td>
                <td class="py-4 px-6 text-gray-500 font-medium">{{ d.phone || '—' }}</td>
                <td class="py-4 px-6 text-gray-600">{{ d.vehicle }}</td>
                <td class="py-4 px-6 font-mono text-gray-700">{{ d.plate }}</td>
                <td class="py-4 px-6 font-bold text-gray-900">{{ d.earnings | number:'1.1-1' }} TND</td>
                <td class="py-4 px-6">
                  <span [ngClass]="{
                    'bg-green-100 text-green-700': d.status === 'VALIDATED',
                    'bg-yellow-100 text-yellow-700': d.status === 'PENDING',
                    'bg-red-100 text-red-700': d.status === 'REFUSED'
                  }" class="font-extrabold text-[10px] px-2.5 py-1 rounded-full">
                    {{ d.status === 'VALIDATED' ? 'Actif' : (d.status === 'PENDING' ? 'En attente' : 'Suspendu') }}
                  </span>
                </td>
                <td class="py-4 px-6">
                  <div class="flex items-center gap-1.5 flex-wrap">
                    <button (click)="viewLicense(d)" class="px-2.5 py-1 bg-blue-50 text-blue-700 rounded-lg text-[10px] font-bold hover:bg-blue-100 transition">
                      <i class="fa-solid fa-folder-open mr-1"></i>Dossier
                    </button>

                    <div *ngIf="d.status === 'PENDING'" class="flex gap-1">
                      <button (click)="validate(d)" class="px-2.5 py-1 bg-green-100 text-green-700 rounded-lg text-[10px] font-bold hover:bg-green-200 transition">
                        ✓ Valider
                      </button>
                      <button (click)="refuse(d)" class="px-2.5 py-1 bg-red-100 text-red-700 rounded-lg text-[10px] font-bold hover:bg-red-200 transition">
                        ✗ Refuser
                      </button>
                    </div>

                    <button *ngIf="d.status === 'VALIDATED'" (click)="refuse(d)" class="px-2.5 py-1 bg-amber-50 text-amber-700 rounded-lg text-[10px] font-bold hover:bg-amber-100 transition">
                      ⛔ Suspendre
                    </button>

                    <button *ngIf="d.status === 'REFUSED'" (click)="validate(d)" class="px-2.5 py-1 bg-green-100 text-green-700 rounded-lg text-[10px] font-bold hover:bg-green-200 transition">
                      ✓ Réactiver
                    </button>

                    <button (click)="deleteDriver(d)" class="px-2.5 py-1 bg-red-50 text-red-600 rounded-lg text-[10px] font-bold hover:bg-red-100 transition">
                      <i class="fa-solid fa-trash-can mr-1"></i>Supprimer
                    </button>
                  </div>
                </td>
              </tr>
              <tr *ngIf="drivers.length === 0">
                <td colspan="7" class="py-12 text-center text-gray-400 text-sm">
                  Aucun chauffeur trouvé.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Modal de consultation du dossier et permis du chauffeur -->
      <div *ngIf="selectedDriver" class="fixed inset-0 bg-black/60 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4">
          <div class="flex justify-between items-start border-b border-gray-100 pb-3">
            <div>
              <span class="text-[10px] font-extrabold uppercase text-[#D4A000] bg-yellow-50 px-2.5 py-0.5 rounded-full border border-yellow-200">
                Dossier Chauffeur #{{ selectedDriver.id }}
              </span>
              <h3 class="text-base font-black text-gray-900 mt-1">{{ selectedDriver.name }}</h3>
            </div>
            <button (click)="selectedDriver = null" class="w-8 h-8 rounded-full bg-gray-100 text-gray-500 hover:bg-gray-200 flex items-center justify-center">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>

          <div class="space-y-2.5 text-xs">
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Catégorie véhicule :</span>
              <span class="font-bold text-gray-800">{{ selectedDriver.vehicle }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Immatriculation :</span>
              <span class="font-mono font-bold text-gray-800">{{ selectedDriver.plate }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Téléphone :</span>
              <span class="font-bold text-gray-800">{{ selectedDriver.phone || 'Non renseigné' }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Total des gains :</span>
              <span class="font-bold text-green-600">{{ selectedDriver.earnings | number:'1.1-1' }} TND</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Statut du dossier :</span>
              <span class="font-bold uppercase" [ngClass]="selectedDriver.status === 'VALIDATED' ? 'text-green-600' : (selectedDriver.status === 'PENDING' ? 'text-yellow-600' : 'text-red-500')">
                {{ selectedDriver.status }}
              </span>
            </div>

            <!-- Photos CIN et Permis -->
            <div class="pt-1">
              <p class="text-[11px] font-black uppercase text-gray-500 mb-2">Pièces Justificatives</p>
              <div class="grid grid-cols-2 gap-2.5">
                <!-- CIN -->
                <div class="border border-gray-200 rounded-2xl p-2 bg-gray-50">
                  <span class="block text-[10px] font-bold text-gray-600 mb-1">
                    <i class="fa-solid fa-address-card text-yellow-600 mr-1"></i> Carte d'Identité
                  </span>
                  <div *ngIf="selectedDriver.idCardPhoto" (click)="openZoom(selectedDriver.idCardPhoto, 'Carte d Identité - ' + selectedDriver.name)" class="cursor-pointer group relative rounded-xl overflow-hidden border border-gray-200 bg-black/10">
                    <img [src]="selectedDriver.idCardPhoto" alt="CIN" class="w-full h-18 object-cover group-hover:scale-105 transition duration-200">
                    <div class="absolute inset-0 bg-black/30 opacity-0 group-hover:opacity-100 flex items-center justify-center text-white text-[10px] font-bold transition">
                      Agrandir
                    </div>
                  </div>
                  <div *ngIf="!selectedDriver.idCardPhoto" class="h-16 bg-gray-100 rounded-xl flex items-center justify-center text-gray-400 text-[10px] text-center p-1">
                    Non fournie
                  </div>
                </div>

                <!-- Permis -->
                <div class="border border-gray-200 rounded-2xl p-2 bg-gray-50">
                  <span class="block text-[10px] font-bold text-gray-600 mb-1">
                    <i class="fa-solid fa-id-badge text-yellow-600 mr-1"></i> Permis
                  </span>
                  <div *ngIf="selectedDriver.licensePhoto" (click)="openZoom(selectedDriver.licensePhoto, 'Permis - ' + selectedDriver.name)" class="cursor-pointer group relative rounded-xl overflow-hidden border border-gray-200 bg-black/10">
                    <img [src]="selectedDriver.licensePhoto" alt="Permis" class="w-full h-18 object-cover group-hover:scale-105 transition duration-200">
                    <div class="absolute inset-0 bg-black/30 opacity-0 group-hover:opacity-100 flex items-center justify-center text-white text-[10px] font-bold transition">
                      Agrandir
                    </div>
                  </div>
                  <div *ngIf="!selectedDriver.licensePhoto" class="h-16 bg-gray-100 rounded-xl flex items-center justify-center text-gray-400 text-[10px] text-center p-1">
                    Non fournie
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="pt-2 flex gap-2">
            <button (click)="deleteDriver(selectedDriver)" class="py-2.5 px-3 bg-red-50 hover:bg-red-100 text-red-600 font-bold rounded-xl text-xs transition flex items-center gap-1">
              <i class="fa-solid fa-trash-can"></i> Supprimer
            </button>
            <button (click)="selectedDriver = null" class="flex-1 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold rounded-xl text-xs transition">
              Fermer
            </button>
          </div>
        </div>
      </div>

      <!-- Modal zoom image -->
      <div *ngIf="zoomedImage" (click)="zoomedImage = null" class="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4">
        <div class="relative max-w-2xl w-full bg-white rounded-3xl p-4 shadow-2xl space-y-3" (click)="$event.stopPropagation()">
          <div class="flex justify-between items-center border-b border-gray-100 pb-2">
            <h4 class="text-sm font-black text-gray-900">{{ zoomedImage.title }}</h4>
            <button (click)="zoomedImage = null" class="w-8 h-8 rounded-full bg-gray-100 hover:bg-gray-200 text-gray-600 flex items-center justify-center">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>
          <div class="flex justify-center bg-gray-900 rounded-2xl overflow-hidden max-h-[70vh]">
            <img [src]="zoomedImage.src" [alt]="zoomedImage.title" class="object-contain max-h-[70vh] w-auto">
          </div>
          <div class="text-right">
            <button (click)="zoomedImage = null" class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold rounded-xl text-xs">
              Fermer
            </button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class DriversComponent implements OnInit {
  drivers: any[] = [];
  loading = false;
  error: string | null = null;
  selectedDriver: any = null;
  zoomedImage: { src: string; title: string } | null = null;

  constructor(
    private driverService: DriverService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadDrivers();
  }

  loadDrivers(): void {
    this.loading = true;
    this.error = null;

    this.driverService.getAllDrivers().subscribe({
      next: (data) => {
        this.drivers = (data || []).map((d: any) => ({
          id: d.id,
          name: `${d.user?.firstName || 'Chauffeur'} ${d.user?.lastName || ''}`.trim(),
          phone: d.user?.phone,
          vehicle: d.vehicleType || 'MOTO',
          plate: d.vehiclePlate || '—',
          licenseNumber: d.licenseNumber || 'PERM-77889',
          idCardPhoto: d.idCardPhoto || null,
          licensePhoto: d.licensePhoto || null,
          earnings: d.totalEarnings ?? 0.0,
          status: d.status || 'PENDING'
        }));
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur chargement chauffeurs:', err);
        this.error = 'Impossible de charger les chauffeurs. Vérifiez que le serveur est démarré.';
        this.loading = false;
      }
    });
  }

  viewLicense(d: any): void {
    this.selectedDriver = d;
  }

  openZoom(src: string, title: string): void {
    this.zoomedImage = { src, title };
  }

  validate(d: any): void {
    this.driverService.validateDriver(d.id).subscribe({
      next: () => { d.status = 'VALIDATED'; },
      error: (err) => console.error('Erreur validation:', err)
    });
  }

  refuse(d: any): void {
    this.driverService.refuseDriver(d.id).subscribe({
      next: () => { d.status = 'REFUSED'; },
      error: (err) => console.error('Erreur refus:', err)
    });
  }

  deleteDriver(d: any): void {
    if (!confirm(`Supprimer définitivement le chauffeur ${d.name} de la base de données ?`)) {
      return;
    }
    this.http.delete(`${environment.apiUrl}/admin/drivers/${d.id}`).subscribe({
      next: () => {
        this.drivers = this.drivers.filter(driver => driver.id !== d.id);
        if (this.selectedDriver?.id === d.id) {
          this.selectedDriver = null;
        }
      },
      error: (err) => {
        console.error('Erreur suppression chauffeur:', err);
        alert('Erreur lors de la suppression de la base de données.');
      }
    });
  }
}
