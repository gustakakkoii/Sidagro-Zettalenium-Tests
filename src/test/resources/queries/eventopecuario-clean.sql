-- 1. Remove os anexos do Evento Pecuário
delete
from ANEXO_EVENTO_PECUARIO aep
where aep.EVENTO_PECUARIO_ID in (
    select ep.ID
    from EVENTO_PECUARIO ep
    where ep.NOME_EVENTO = ':id'
);

-- 2. Remove os vínculos do Evento Pecuário com espécies
delete
from EVENTO_PECUARIO_ESPECIE epe
where epe.EVENTO_PECUARIO_ID in (
    select ep.ID
    from EVENTO_PECUARIO ep
    where ep.NOME_EVENTO = ':id'
);

-- 3. Remove os vínculos do Evento Pecuário com profissionais da área animal
delete
from EVENTO_PECUARIO_PROFISSIONAL_ANIMAL eppa
where eppa.EVENTO_PECUARIO_ID in (
    select ep.ID
    from EVENTO_PECUARIO ep
    where ep.NOME_EVENTO = ':id'
);

-- 4. Remove o Evento Pecuário
delete
from EVENTO_PECUARIO ep
where ep.ID in (
    select ep2.ID
    from EVENTO_PECUARIO ep2
    where ep2.NOME_EVENTO = ':id'
);
