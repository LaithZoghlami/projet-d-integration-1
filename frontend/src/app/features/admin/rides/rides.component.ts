import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RideService } from '../../../core/services/ride.service';

@Component({
  selector: 'app-admin-rides',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 class="text-xl font-black text-gray-900">Surveillance des courses</h2>
          <p class="text-xs text-gray-500">Toutes les réservations réelles enregistrées dans le système</p>
        </div>
        <div class="flex items-center gap-2">
          <button 
            (click)="loadRides()"
            class="px-3.5 py-2 bg-white border border-gray-200 text-gray-700 rounded-xl text-xs font-bold hover:bg-gray-50 shadow-sm flex items-center gap-1.5 transition">
            <i class="fa-solid fa-arrows-rotate" [ngClass]="{'animate-spin': loading}"></i>
            <span>Actualiser</span>
          </button>
        </div>
      </div>

      <!-- Filtres & Recherche -->
      <div class="bg-white p-4 rounded-3xl shadow-sm border border-gray-100 flex flex-col md:flex-row gap-3 items-center justify-between">
        <!-- Status Tabs -->
        <div class="flex items-center gap-1.5 overflow-x-auto w-full md:w-auto pb-1 md:pb-0 text-xs font-bold">
          <button 
            *ngFor="let s of statusFilters"
            (click)="selectedStatus = s.value"
            [ngClass]="selectedStatus === s.value ? 'bg-[#F5C518] text-[#1A1A1A] font-black' : 'bg-gray-100 text-gray-600 hover:bg-gray-200'"
            class="px-3 py-1.5 rounded-xl whitespace-nowrap transition">
            {{ s.label }} ({{ countByStatus(s.value) }})
          </button>
        </div>

        <!-- Search Bar -->
        <div class="relative w-full md:w-64">
          <i class="fa-solid fa-magnifying-glass absolute left-3.5 top-3 text-gray-400 text-xs"></i>
          <input 
            type="text" 
            [(ngModel)]="searchQuery" 
            placeholder="Rechercher par trajet, ID, chauffeur..." 
            class="w-full pl-9 pr-3 py-2 bg-gray-50 border border-gray-200 rounded-xl text-xs font-medium text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#F5C518]">
        </div>
      </div>

      <!-- Table des courses -->
      <div class="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-left border-collapse text-xs">
            <thead>
              <tr class="border-b border-gray-100 uppercase text-gray-400 bg-gray-50 font-extrabold text-[11px]">
                <th class="py-3.5 px-6">ID</th>
                <th class="py-3.5 px-6">Chauffeur</th>
                <th class="py-3.5 px-6">Trajet</th>
                <th class="py-3.5 px-6">Prix</th>
                <th class="py-3.5 px-6">Statut</th>
                <th class="py-3.5 px-6 text-right">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100">
              <tr *ngFor="let r of filteredRides" class="hover:bg-gray-50 transition cursor-pointer" (click)="selectedRide = r">
                <td class="py-4 px-6 font-mono text-gray-500 font-bold">#{{ r.id }}</td>
                <td class="py-4 px-6 font-semibold text-gray-800">
                  <div class="flex items-center gap-2">
                    <div class="w-6 h-6 rounded-full bg-yellow-100 text-yellow-800 flex items-center justify-center font-bold text-[10px]">
                      <i class="fa-solid fa-user"></i>
                    </div>
                    <span>{{ r.driverName || 'Non assigné' }}</span>
                  </div>
                </td>
                <td class="py-4 px-6 text-gray-600 font-medium">
                  <div class="flex items-center gap-1.5">
                    <span class="truncate max-w-[120px]">{{ r.originAddress }}</span>
                    <i class="fa-solid fa-arrow-right text-[10px] text-gray-400"></i>
                    <span class="truncate max-w-[120px]">{{ r.destAddress }}</span>
                  </div>
                </td>
                <td class="py-4 px-6 font-black text-gray-900">
                  {{ (r.finalPrice || r.estimatedPrice) | number:'1.1-1' }} TND
                </td>
                <td class="py-4 px-6">
                  <span [ngClass]="{
                    'bg-yellow-100 text-yellow-800': r.status === 'PENDING',
                    'bg-blue-100 text-blue-800': r.status === 'ACCEPTED' || r.status === 'IN_PROGRESS',
                    'bg-green-100 text-green-800': r.status === 'COMPLETED',
                    'bg-red-100 text-red-800': r.status === 'CANCELLED'
                  }" class="font-extrabold text-[10px] px-2.5 py-1 rounded-full uppercase">
                    {{ r.status }}
                  </span>
                </td>
                <td class="py-4 px-6 text-right">
                  <button (click)="selectedRide = r; $event.stopPropagation()" class="px-2.5 py-1 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-[10px] font-bold transition">
                    Détails
                  </button>
                </td>
              </tr>
              <tr *ngIf="filteredRides.length === 0">
                <td colspan="6" class="py-12 text-center text-gray-400 text-sm">
                  Aucune course trouvée pour ces critères.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Modal Détails Course -->
      <div *ngIf="selectedRide" class="fixed inset-0 bg-black/60 z-50 flex items-center justify-center p-4">
        <div class="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4">
          <div class="flex justify-between items-start border-b border-gray-100 pb-3">
            <div>
              <span class="text-[10px] font-extrabold uppercase text-[#D4A000] bg-yellow-50 px-2.5 py-0.5 rounded-full border border-yellow-200">
                Course #{{ selectedRide.id }}
              </span>
              <h3 class="text-base font-black text-gray-900 mt-1">Détails de la réservation</h3>
            </div>
            <button (click)="selectedRide = null" class="w-8 h-8 rounded-full bg-gray-100 text-gray-500 hover:bg-gray-200 flex items-center justify-center">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>

          <div class="space-y-2.5 text-xs">
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Chauffeur assigné :</span>
              <span class="font-bold text-gray-800">{{ selectedRide.driverName || 'Non assigné' }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Client :</span>
              <span class="font-bold text-gray-800">{{ selectedRide.customerName || 'Client' }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Lieu de départ :</span>
              <span class="font-medium text-gray-800 text-right">{{ selectedRide.originAddress }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Destination :</span>
              <span class="font-medium text-gray-800 text-right">{{ selectedRide.destAddress }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Catégorie véhicule :</span>
              <span class="font-bold text-gray-800">{{ selectedRide.vehicleType || 'MOTO' }}</span>
            </div>
            <div class="flex justify-between py-1.5 border-b border-gray-100">
              <span class="text-gray-400 font-bold">Montant :</span>
              <span class="font-black text-gray-900 text-sm">{{ (selectedRide.finalPrice || selectedRide.estimatedPrice) | number:'1.1-1' }} TND</span>
            </div>
            <div class="flex justify-between py-1.5">
              <span class="text-gray-400 font-bold">Statut actuel :</span>
              <span class="font-black uppercase" [ngClass]="selectedRide.status === 'COMPLETED' ? 'text-green-600' : (selectedRide.status === 'CANCELLED' ? 'text-red-500' : 'text-yellow-600')">
                {{ selectedRide.status }}
              </span>
            </div>
          </div>

          <div class="pt-2">
            <button (click)="selectedRide = null" class="w-full py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold rounded-xl text-xs transition">
              Fermer
            </button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class RidesComponent implements OnInit {
  rides: any[] = [];
  loading = false;
  selectedRide: any = null;
  selectedStatus: string = 'ALL';
  searchQuery: string = '';

  statusFilters = [
    { label: 'Toutes', value: 'ALL' },
    { label: 'Terminées', value: 'COMPLETED' },
    { label: 'Annulées', value: 'CANCELLED' },
    { label: 'En attente', value: 'PENDING' },
    { label: 'En cours', value: 'IN_PROGRESS' }
  ];

  constructor(private rideService: RideService) {}

  ngOnInit(): void {
    this.loadRides();
  }

  loadRides(): void {
    this.loading = true;
    this.rideService.getAdminRides().subscribe({
      next: (res) => {
        this.rides = res?.content || [];
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur chargement courses admin:', err);
        this.rides = [];
        this.loading = false;
      }
    });
  }

  get filteredRides(): any[] {
    return this.rides.filter(r => {
      const matchStatus = this.selectedStatus === 'ALL' || r.status === this.selectedStatus;
      if (!matchStatus) return false;

      if (!this.searchQuery.trim()) return true;
      const q = this.searchQuery.toLowerCase();
      return (
        String(r.id).includes(q) ||
        (r.driverName && r.driverName.toLowerCase().includes(q)) ||
        (r.originAddress && r.originAddress.toLowerCase().includes(q)) ||
        (r.destAddress && r.destAddress.toLowerCase().includes(q))
      );
    });
  }

  countByStatus(status: string): number {
    if (status === 'ALL') return this.rides.length;
    return this.rides.filter(r => r.status === status).length;
  }
}
