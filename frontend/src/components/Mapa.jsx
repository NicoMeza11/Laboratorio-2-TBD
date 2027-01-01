import { useEffect, useRef } from 'react';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';

const SANTIAGO = [-33.45, -70.66];
const texto = (t) => Object.assign(document.createElement('span'), { textContent: t });

export default function Mapa({ punto, radio, geojson, estilo, etiqueta, onClick }) {
  const div = useRef(null);
  const mapa = useRef(null);
  const capas = useRef(null);
  const clic = useRef(onClick);
  useEffect(() => { clic.current = onClick; });

  useEffect(() => {
    mapa.current = L.map(div.current).setView(SANTIAGO, 12);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap',
    }).addTo(mapa.current);
    capas.current = L.layerGroup().addTo(mapa.current);
    mapa.current.on('click', (e) => {
      const { lat, lng } = e.latlng.wrap();
      clic.current?.({ lat, lng });
    });
    return () => mapa.current.remove();
  }, []);

  useEffect(() => {
    capas.current.clearLayers();
    if (punto) {
      L.circleMarker(punto, { color: '#e11d48', radius: 8, fillOpacity: 1 }).addTo(capas.current);
      if (radio) L.circle(punto, { radius: radio, color: '#e11d48', weight: 1 }).addTo(capas.current);
    }
    if (!geojson) return;
    const capa = L.geoJSON(geojson, {
      style: estilo,
      pointToLayer: (_, latlng) => L.circleMarker(latlng, { radius: 7, fillOpacity: 0.9 }),
      onEachFeature: (f, l) => etiqueta && l.bindTooltip(texto(etiqueta(f.properties))),
    }).addTo(capas.current);
    if (!punto && capa.getBounds().isValid()) mapa.current.fitBounds(capa.getBounds());
  }, [punto, radio, geojson, estilo, etiqueta]);

  return <div ref={div} className="h-96 w-full rounded-2xl border border-gray-200 relative z-0" />;
}
