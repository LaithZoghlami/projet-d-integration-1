import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { DriverService } from '../../../core/services/driver.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit, OnDestroy {
  stats = {
    activeRides: 0,
    onlineDrivers: 0,
    revenueToday: 0
  };

  pendingDrivers: any[] = [];
  selectedDriver: any = null;
  zoomedImage: { src: string; title: string } | null = null;
  private refreshTimer: any = null;

  constructor(
    private driverService: DriverService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadStats();
    this.loadPendingDrivers();
    this.refreshTimer = setInterval(() => {
      this.loadStats();
      this.loadPendingDrivers();
    }, 10000);
  }

  ngOnDestroy(): void {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
      this.refreshTimer = null;
    }
  }

  loadStats(): void {
    this.driverService.getAdminStats().subscribe({
      next: (data) => {
        if (data) {
          this.stats.activeRides = data.activeRides ?? 0;
          this.stats.onlineDrivers = data.onlineDrivers ?? 0;
          this.stats.revenueToday = data.revenueToday ?? 0;
        }
      },
      error: () => {}
    });
  }

  loadPendingDrivers(): void {
    this.driverService.getPendingDrivers().subscribe({
      next: (drivers) => {
        this.pendingDrivers = (drivers || []).map((d: any) => ({
          id: d.id,
          name: ((d.user?.firstName || 'Chauffeur') + ' ' + (d.user?.lastName || '')).trim(),
          phone: d.user?.phone || 'Non renseigné',
          email: d.user?.email || '—',
          vehicle: d.vehicleType || 'MOTO',
          plate: d.vehiclePlate || '—',
          licenseNumber: d.licenseNumber || 'PERM-99123',
          idCardPhoto: d.idCardPhoto || null,
          licensePhoto: d.licensePhoto || null,
          date: d.user?.createdAt ? new Date(d.user.createdAt).toLocaleDateString('fr-TN') : 'Récent',
          time: d.user?.createdAt ? new Date(d.user.createdAt).toLocaleTimeString('fr-TN', { hour: '2-digit', minute: '2-digit' }) : '',
          rating: (d.averageRating ?? 5.0).toFixed(1),
          status: d.status || 'PENDING'
        }));
      },
      error: () => {
        this.pendingDrivers = [];
      }
    });
  }

  viewLicense(driver: any): void {
    this.selectedDriver = driver;
  }

  openZoom(src: string, title: string, event?: Event): void {
    if (event) event.stopPropagation();
    this.zoomedImage = { src, title };
  }

  closeZoom(): void {
    this.zoomedImage = null;
  }

  deleteDriver(driver: any): void {
    if (!confirm(`Supprimer définitivement la candidature de ${driver.name} de la base de données ?`)) {
      return;
    }
    this.http.delete(`${environment.apiUrl}/admin/drivers/${driver.id}`).subscribe({
      next: () => {
        this.pendingDrivers = this.pendingDrivers.filter(d => d.id !== driver.id);
        if (this.selectedDriver?.id === driver.id) {
          this.selectedDriver = null;
        }
        this.loadStats();
      },
      error: (err) => {
        console.error('Erreur suppression chauffeur:', err);
        alert('Erreur lors de la suppression de la base de données.');
      }
    });
  }

  validateDriver(driver: any): void {
    driver.status = 'VALIDATED';
    this.driverService.validateDriver(driver.id).subscribe({
      next: () => {
        this.loadStats();
        setTimeout(() => this.loadPendingDrivers(), 600);
      },
      error: () => {}
    });
  }

  refuseDriver(driver: any): void {
    driver.status = 'REFUSED';
    this.driverService.refuseDriver(driver.id).subscribe({
      next: () => {
        this.loadStats();
        setTimeout(() => this.loadPendingDrivers(), 600);
      },
      error: () => {}
    });
  }
}
