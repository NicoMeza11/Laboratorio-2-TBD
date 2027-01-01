import { useEffect, useState } from 'react';
import axiosClient from '../api/Axios';

export default function PuntosInteres({ id }) {
  const [puntos, setPuntos] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    axiosClient.get(`/alojamientos/${id}/puntos-interes`)
      .then((r) => setPuntos(r.data))
      .catch(() => setError(true));
  }, [id]);

  return (
    <section className="bg-white p-6 rounded-2xl border border-gray-100 shadow-xs">
      <h2 className="text-xl font-bold text-gray-900 mb-4">Qué hay cerca</h2>
      {error && <p className="text-sm text-red-600">No se pudieron cargar los puntos de interés.</p>}
      {puntos?.length === 0 && <p className="text-sm text-gray-500">Aún no hay distancias calculadas.</p>}
      <ul className="text-sm text-gray-700 space-y-1">
        {puntos?.map((p) => (
          <li key={p.puntoInteresId}>
            <strong>{p.categoria}:</strong> {p.nombre}, a {Math.round(p.distanciaMetros)} m
          </li>
        ))}
      </ul>
    </section>
  );
}
