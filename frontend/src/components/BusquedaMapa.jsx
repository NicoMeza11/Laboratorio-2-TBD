import { useState } from 'react';
import axiosClient from '../api/Axios';
import Mapa from './Mapa';

const etiqueta = (p) => `${p.titulo} · $${Number(p.precioBaseNoche).toLocaleString('es-CL')}`;

export default function BusquedaMapa({ checkin, checkout, huespedes, tarjeta }) {
  const [punto, setPunto] = useState(null);
  const [radio, setRadio] = useState(2000);
  const [datos, setDatos] = useState(null);
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');

  const buscar = async () => {
    setError('');
    setDatos(null);
    if (!punto || !checkin || !checkout) {
      return setError('Marca un punto en el mapa y elige las fechas de llegada y salida.');
    }
    try {
      const [{ data }, todos] = await Promise.all([
        axiosClient.get('/alojamientos/cercanos', {
          params: { ...punto, radio, checkin, checkout, huespedes: Number(huespedes) || 1 },
        }),
        axiosClient.get('/alojamientos'),
      ]);
      // /cercanos no trae ciudad ni estadía mínima: se completan con la lista general
      setItems(data.features.map(({ properties: p }) => ({
        ...todos.data.find((a) => a.id === p.id), ...p,
      })));
      setDatos(data);
    } catch (e) {
      setError(e.response?.data?.message || e.response?.data?.error || 'No se pudo buscar. Revisa las fechas.');
    }
  };

  return (
    <section className="mb-8 space-y-3">
      <h2 className="text-xl font-bold text-gray-900">Buscar cerca de un punto</h2>
      <Mapa punto={punto} radio={radio} geojson={datos} etiqueta={etiqueta} onClick={(p) => { setPunto(p); setDatos(null); }} />
      <div className="flex flex-wrap items-center gap-3 text-sm">
        <label>
          Radio: {radio / 1000} km{' '}
          <input type="range" min="500" max="20000" step="500" value={radio}
            onChange={(e) => { setRadio(Number(e.target.value)); setDatos(null); }} />
        </label>
        <button type="button" onClick={buscar} className="bg-rose-600 text-white font-bold py-2 px-4 rounded-lg">
          Buscar en el mapa
        </button>
      </div>
      {error && <p className="text-sm text-red-600">{error}</p>}
      {datos && items.length === 0 && <p className="text-sm">No hay alojamientos disponibles en ese radio.</p>}
      {datos && items.length > 0 && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">{items.map(tarjeta)}</div>
      )}
    </section>
  );
}
