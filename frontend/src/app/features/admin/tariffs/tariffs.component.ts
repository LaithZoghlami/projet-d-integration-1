import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

interface TariffItem {
  type: string;
  label: string;
  desc: string;
  basePrice: number;
  pricePerKm: number;
  icon: string;
  isSaving?: boolean;
  saveSuccess?: boolean;
}

@Component({
  selector: 'app-admin-tariffs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="space-y-6">
      <div>
        <h2 class="text-xl font-black text-gray-900">Gestion des Tarifs Officiels</h2>
        <p class="text-xs text-gray-500">Ajustez le prix de base et le tarif au kilomètre par catégorie de véhicule (persisté en base de données)</p>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div *ngFor="let t of tariffs" class="bg-white rounded-3xl p-6 shadow-sm border border-gray-100 flex flex-col justify-between">
          <div>
            <div class="w-12 h-12 rounded-2xl bg-yellow-50 text-[#1A1A1A] flex items-center justify-center text-xl mb-4">
              <i [class]="t.icon"></i>
            </div>
            <h3 class="text-base font-extrabold text-gray-900">{{ t.label }}</h3>
            <p class="text-xs text-gray-400 mb-4">{{ t.desc }}</p>

            <div class="space-y-3">
              <div>
                <label class="block text-xs font-bold text-gray-500 uppercase">Prix de base (TND)</label>
                <input type="number" step="0.1" [(ngModel)]="t.basePrice" class="w-full mt-1 p-2.5 bg-gray-50 border border-gray-200 rounded-xl text-sm font-bold text-gray-900 focus:outline-none focus:ring-2 focus:ring-[#F5C518]">
              </div>
              <div>
                <label class="block text-xs font-bold text-gray-500 uppercase">Tarif au km (TND)</label>
                <input type="number" step="0.1" [(ngModel)]="t.pricePerKm" class="w-full mt-1 p-2.5 bg-gray-50 border border-gray-200 rounded-xl text-sm font-bold text-gray-900 focus:outline-none focus:ring-2 focus:ring-[#F5C518]">
              </div>
            </div>
          </div>

          <div class="mt-6 space-y-2">
            <div *ngIf="t.saveSuccess" class="p-2 bg-green-50 border border-green-200 rounded-xl text-green-700 text-xs font-bold text-center flex items-center justify-center gap-1.5">
              <i class="fa-solid fa-check"></i>
              <span>Tarif enregistré avec succès</span>
            </div>

            <button 
              (click)="saveTariff(t)" 
              [disabled]="t.isSaving"
              class="w-full py-2.5 bg-[#F5C518] hover:bg-[#E5B50A] text-[#1A1A1A] font-bold rounded-xl text-xs transition shadow-sm disabled:opacity-50 flex items-center justify-center gap-2">
              <i *ngIf="t.isSaving" class="fa-solid fa-spinner fa-spin"></i>
              <span>{{ t.isSaving ? 'Enregistrement...' : 'Enregistrer' }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class TariffsComponent implements OnInit {
  tariffs: TariffItem[] = [
    { type: 'MOTO', label: 'Moto Standard', desc: 'Déplacements urbains rapides', basePrice: 2.0, pricePerKm: 0.8, icon: 'fa-solid fa-motorcycle' },
    { type: 'TAXI', label: 'Taxi Grand Confort', desc: 'Maxi scooter & berline moto', basePrice: 3.5, pricePerKm: 1.2, icon: 'fa-solid fa-taxi' },
    { type: 'EXPRESS', label: 'Express / Colis', desc: 'Livraison express urgente', basePrice: 5.0, pricePerKm: 1.8, icon: 'fa-solid fa-truck-fast' }
  ];

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadTariffs();
  }

  loadTariffs(): void {
    this.http.get<any[]>(`${environment.apiUrl}/tariffs`).subscribe({
      next: (data) => {
        if (data && Array.isArray(data)) {
          data.forEach(dbTariff => {
            const local = this.tariffs.find(t => t.type === dbTariff.vehicleType);
            if (local) {
              local.basePrice = dbTariff.basePrice;
              local.pricePerKm = dbTariff.pricePerKm;
            }
          });
        }
      },
      error: (err) => console.error('Erreur chargement tarifs:', err)
    });
  }

  saveTariff(t: TariffItem): void {
    t.isSaving = true;
    t.saveSuccess = false;

    const payload = {
      vehicleType: t.type,
      basePrice: t.basePrice,
      pricePerKm: t.pricePerKm
    };

    this.http.put(`${environment.apiUrl}/admin/tariffs/${t.type}`, payload).subscribe({
      next: () => {
        t.isSaving = false;
        t.saveSuccess = true;
        setTimeout(() => { t.saveSuccess = false; }, 3000);
      },
      error: (err) => {
        console.error('Erreur sauvegarde tarif:', err);
        t.isSaving = false;
      }
    });
  }
}
