import { AfterViewInit, Component, ElementRef, EventEmitter, Input, OnChanges, OnDestroy, Output, ViewChild } from '@angular/core';
import { GeoJsonObject } from 'geojson';
import * as L from 'leaflet';
import { MeetingPoint } from '../model/hike';

@Component({
  selector: 'trail-map',
  templateUrl: './trail-map.html',
  styleUrl: './trail-map.css'
})
export class TrailMap implements OnChanges, AfterViewInit, OnDestroy {
  @Input() geometry = '';
  @Input() point: MeetingPoint | null = null;
  @Input() editable = false;
  @Output() pointChange = new EventEmitter<MeetingPoint>();
  @ViewChild('surface', { static: true }) surface!: ElementRef<HTMLElement>;
  private map?: L.Map;
  private route?: L.GeoJSON;
  private marker?: L.CircleMarker;
  private shownGeometry = '';

  ngAfterViewInit() {
    this.map = L.map(this.surface.nativeElement, {
      scrollWheelZoom: false, zoomAnimation: false, fadeAnimation: false,
    }).setView([45.51, -75.83], 12);
    // The route and meeting point are independent of the basemap and remain visible if tiles fail.
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(this.map);
    this.map.on('click', event => {
      if (this.editable) this.pointChange.emit({
        latitude: +event.latlng.lat.toFixed(6),
        longitude: +L.Util.wrapNum(event.latlng.lng, [-180, 180]).toFixed(6)
      });
    });
    this.refresh();
  }

  ngOnChanges() { this.refresh(); }
  ngOnDestroy() { this.map?.remove(); }

  private refresh() {
    if (!this.map) return;
    if (this.geometry !== this.shownGeometry) {
      this.route?.remove();
      this.shownGeometry = this.geometry;
      if (this.geometry) {
        this.route = L.geoJSON(JSON.parse(this.geometry) as GeoJsonObject, {
          style: { color: '#176348', weight: 5, opacity: 0.9 }
        }).addTo(this.map);
        const bounds = this.route.getBounds();
        if (bounds.isValid()) this.map.fitBounds(bounds, { padding: [22, 22], maxZoom: 16, animate: false });
      }
    }
    this.marker?.remove();
    if (this.point && Number.isFinite(this.point.latitude) && Number.isFinite(this.point.longitude)) {
      this.marker = L.circleMarker([this.point.latitude, this.point.longitude], {
        color: '#fff', fillColor: '#b34023', fillOpacity: 1, radius: 9, weight: 3
      }).bindTooltip('Point de rencontre').addTo(this.map);
      if (!this.editable && !this.map.getBounds().contains(this.marker.getLatLng())) {
        const bounds = this.route?.getBounds() ?? L.latLngBounds([]);
        this.map.fitBounds(bounds.extend(this.marker.getLatLng()), { padding: [22, 22], maxZoom: 16, animate: false });
      }
    }
  }
}
