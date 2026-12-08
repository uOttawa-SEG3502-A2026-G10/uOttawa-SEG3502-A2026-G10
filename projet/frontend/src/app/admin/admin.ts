import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { AuthenticationService } from '../authentication-service';
import { HikerProfile, levels } from '../hikers/model/hiker';
import { Trail } from '../hikes/model/hike';
import { HikesService } from '../hikes/service/hikes-service';
import { ottawaDateTime } from '../ottawa-date';
import { RequestMessages } from '../request-messages/request-messages';
import { RequestState } from '../request-messages/request-state';
import { MembershipForm, ReportCriteria, TrailUsageReport } from './model/administration';
import { AdminService } from './service/admin-service';

@Component({
  selector: 'app-admin',
  imports: [FormsModule, RequestMessages],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class Admin implements OnInit {
  private readonly service = inject(AdminService);
  private readonly hikes = inject(HikesService);
  readonly session = inject(AuthenticationService).session;
  readonly request = new RequestState();
  readonly levels = levels;
  targetEmail = '';
  administratorProfile: HikerProfile | null = null;
  membershipForm: MembershipForm = {
    membershipStatus: '', certificateNumber: '', certificateIssueDate: '', certificateExpiryDate: '', organizerLevel: ''
  };
  trails: Trail[] = [];
  reportForm: ReportCriteria = {
    trailId: '', from: ottawaDateTime(new Date()).slice(0, 10),
    to: ottawaDateTime(new Date(Date.now() + 14 * 86400000)).slice(0, 10)
  };
  report: TrailUsageReport | null = null;
  reminderId = '';

  ngOnInit() {
    void this.request.run(async () => { this.trails = await firstValueFrom(this.hikes.trails()); }, { preserveNotice: true });
  }

  findHiker() {
    void this.request.run(async () => {
      this.administratorProfile = null;
      this.setAdminProfile(await firstValueFrom(this.service.hiker(this.targetEmail)));
    });
  }

  saveMembership(record: HikerProfile) {
    void this.request.run(async () => {
      const { membershipStatus, ...certificate } = this.membershipForm;
      const original = this.membershipFields(record);
      const unchanged = certificate.certificateNumber === original.certificateNumber &&
        certificate.certificateIssueDate === original.certificateIssueDate &&
        certificate.certificateExpiryDate === original.certificateExpiryDate &&
        certificate.organizerLevel === original.organizerLevel;
      await firstValueFrom(this.service.updateMembership(record.email, unchanged ? { membershipStatus } : this.membershipForm));
      this.setAdminProfile(await firstValueFrom(this.service.hiker(record.email)));
      this.request.notice = 'Adhésion ou certification mise à jour.';
    });
  }

  generateReport() {
    void this.request.run(async () => {
      this.report = null;
      this.report = await firstValueFrom(this.service.report(this.reportForm));
    });
  }

  closeDue() {
    void this.request.run(async () => {
      const result = await firstValueFrom(this.service.closeDue());
      this.request.notice = `Fermeture exécutée : ${result.processed} randonnée(s) traitée(s).`;
    });
  }

  sendReminders() {
    void this.request.run(async () => {
      await firstValueFrom(this.service.reminders(this.reminderId));
      this.request.notice = 'Rappels traités. Consultez la boîte de courriels de démonstration.';
    });
  }

  private setAdminProfile(record: HikerProfile) {
    this.administratorProfile = record;
    this.membershipForm = this.membershipFields(record);
  }

  private membershipFields(record: HikerProfile): MembershipForm {
    const certificate = record.certification;
    return {
      membershipStatus: record.membership.toLowerCase(),
      certificateNumber: certificate?.number ?? '',
      certificateIssueDate: certificate?.issuedOn ?? '',
      certificateExpiryDate: certificate?.expiresOn ?? '',
      organizerLevel: certificate?.level.toLowerCase() ?? ''
    };
  }
}
