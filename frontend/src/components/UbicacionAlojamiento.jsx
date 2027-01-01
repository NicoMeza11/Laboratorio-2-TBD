import { useState } from 'react';
import axiosClient from '../api/Axios';
import Mapa from './Mapa';

export default function UbicacionAlojamiento({ prop }) {
  const [abierto, setAbierto] = useState(false);
  const [punto, setPunto] = useState(null);
  const [aviso, setAviso] = useState('');
  const [ocupado, setOcupado] = useState(false);

  const ejecutar = async (accion) => {
    if (!punto) return setAviso('Primero marca el punto en el mapa.');
    setOcupado(true);
    setAviso('');
    try {
      setAviso(await accion());
    } catch (e) {
      setAviso(e.response?.data?.error || e.response?.data?.message || 'No se pudo completar la acción.');
    } finally {
      setOcupado(false);
    }
  };

  const guardar = () => ejecutar(async () => {
    await axiosClient.put(`/alojamientos/${prop.id}/ubicacion`, {
      type: 'Point', coordinates: [punto.lng, punto.lat],
    });
    await axiosClient.post(`/alojamientos/${prop.id}/puntos-interes/actualizar`);
    return 'Ubicación guardada y distancias actualizadas.';
  });

  const sugerir = () => ejecutar(async () => {
    const { data } = await axiosClient.get('/alojamientos/precio-sugerido', {
      params: { ...punto, tipoId: prop.tipoId, capacidad: prop.capacidadMax, alojamientoId: prop.id },
    });
    return data.cantidadComparables
      ? `Precio sugerido: $${Number(data.precioSugerido).toLocaleString('es-CL')} (${data.cantidadComparables} similares a 1 km).`
      : 'No hay alojamientos similares a 1 km.';
  });

  return (
    <div className="my-3 text-sm">
      <button type="button" onClick={() => setAbierto(!abierto)} className="underline font-semibold">
        {abierto ? 'Cerrar mapa' : 'Ubicación y precio sugerido'}
      </button>
      {abierto && (
        <div className="mt-2 space-y-2">
          <Mapa punto={punto} onClick={(p) => { setPunto(p); setAviso(''); }} />
          <div className="flex gap-2">
            <button type="button" disabled={ocupado} onClick={guardar} className="bg-gray-900 text-white rounded-lg px-3 py-2 disabled:opacity-50">Guardar ubicación</button>
            <button type="button" disabled={ocupado} onClick={sugerir} className="border rounded-lg px-3 py-2 disabled:opacity-50">Sugerir precio</button>
          </div>
          {aviso && <p role="status">{aviso}</p>}
        </div>
      )}
    </div>
  );
}
