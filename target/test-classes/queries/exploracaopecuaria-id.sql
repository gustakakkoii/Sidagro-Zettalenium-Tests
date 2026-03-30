select ep.ID
from EXPLORACAO_PECUARIA ep
     join ESPECIE e on ep.ESPECIE_ID = e.ID
where e.CODIGOMAPA = ':codigoMapa';