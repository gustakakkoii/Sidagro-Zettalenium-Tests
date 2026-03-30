-- Remove anexos vinculados ao recinto identificado pelo nome
delete
from ANEXO_RECINTO_EVENTO_PECUARIO arep
    using RECINTO_EVENTO_PECUARIO rep
where arep.RECINTO_EVENTO_PECUARIO_ID = rep.ID
    and rep.NOME = ':id';

-- Remove meios de contato vinculados ao recinto identificado pelo nome
delete
from MEIO_CONTATO_RECINTO_EVENTO_PECUARIO mcrep
    using RECINTO_EVENTO_PECUARIO rep
where mcrep.RECINTO_EVENTO_PECUARIO_ID = rep.ID
    and rep.NOME = ':id';

-- Remove vínculos entre recinto de evento pecuário e pessoas
delete
from RECINTO_EVENTO_PECUARIO_PESSOA repp
    using RECINTO_EVENTO_PECUARIO rep
where repp.RECINTO_EVENTO_PECUARIO_ID = rep.ID
    and rep.NOME = ':id';

-- Remove o recinto de evento pecuário identificado pelo nome
delete
from RECINTO_EVENTO_PECUARIO rep
where rep.NOME = ':id';
