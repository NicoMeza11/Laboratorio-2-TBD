import { useCallback, useEffect, useState } from 'react';
import axiosClient from '../api/Axios';
import Mapa from './Mapa';

const color = (v) => (v >= 60 ? '#b91c1c' : v >= 30 ? '#f97316' : v > 0 ? '#facc15' : '#9ca3af');
const estilo = (f) => ({ color: color(f.properties.porcentajeOcupacion), weight: 1, fillOpacity: 0.5 });
const etiqueta = (p) => `${p.barrio}: ${p.porcentajeOcupacion}% ocupación, ${p.alojamientosActivos} activos`;

export default function PresionTuristica() {
  const [mes, setMes] = useState(() => new Date().toLocaleDateString('en-CA').slice(0, 7));
  const [datos, setDatos] = useState(null);
  const [error, setError] = useState('');

  const cargar = useCallback(async (refrescar) => {
    setError('');
    try {
      if (refrescar) await axiosClient.post('/admin/presion-turistica/refrescar');
      const { data } = await axiosClient.get('/admin/presion-turistica', { params: { mes } });
      setDatos(data);
    } catch {
      setDatos(null);
      setError('No se pudo cargar el mapa de presión turística.');
    }
  }, [mes]);

  useEffect(() => { if (mes) cargar(); }, [mes, cargar]);

  return (
    <section className="space-y-3">
      <div className="flex flex-wrap gap-3 items-center">
        <h2 className="text-lg font-bold text-gray-900">Presión turística por barrio</h2>
        <input type="month" value={mes} onChange={(e) => setMes(e.target.value)} className="border rounded-lg px-2 py-1 text-sm" />
        <button type="button" onClick={() => cargar(true)} className="border rounded-lg px-3 py-1 text-sm">Actualizar datos</button>
      </div>
      <p className="text-xs text-gray-600">Ocupación: rojo 60% o más, naranjo 30% a 60%, amarillo bajo 30%, gris sin ocupación.</p>
      {error && <p className="text-sm text-red-600">{error}</p>}
      {datos?.features.length === 0 && <p className="text-sm">No hay datos para este mes.</p>}
      <Mapa geojson={datos} estilo={estilo} etiqueta={etiqueta} />
    </section>
  );
}
