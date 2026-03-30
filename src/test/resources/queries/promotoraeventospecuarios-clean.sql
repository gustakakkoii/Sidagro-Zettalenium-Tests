-- 1) Apaga meios de contato da(s) promotora(s) ligada(s) à PJ do CNPJ informado
delete
from MEIO_CONTATO_PROMOTORA_EVENTOS_PECUARIOS mc using PROMOTORA_EVENTOS_PECUARIOS pe, PESSOA_JURIDICA pj
where mc.PROMOTORA_EVENTOS_PECUARIOS_ID = pe.ID
    and pe.PESSOA_JURIDICA_ID = pj.ID
    and pj.CNPJ = ':id';


-- 2) Apaga anexos diretos da(s) promotora(s) ligada(s) à PJ do CNPJ informado
delete
from ANEXO_PROMOTORA_EVENTOS_PECUARIOS apep using PROMOTORA_EVENTOS_PECUARIOS pe, PESSOA_JURIDICA pj
where apep.PROMOTORA_EVENTOS_PECUARIOS_ID = pe.ID
    and pe.PESSOA_JURIDICA_ID = pj.ID
    and pj.CNPJ = ':id';


-- 3) Apaga a(s) promotora(s) vinculada(s) à PJ do CNPJ informado
delete
from PROMOTORA_EVENTOS_PECUARIOS pe using PESSOA_JURIDICA pj
where pe.PESSOA_JURIDICA_ID = pj.ID
    and pj.CNPJ = ':id';


-- 4) Apaga Vínculos órfãos (que não são usados por nenhuma promotora)
delete
from VINCULO_PROMOTORA_EVENTOS_PECUARIOS vpep
where vpep.ID in (
               select vpep2.ID
               from VINCULO_PROMOTORA_EVENTOS_PECUARIOS vpep2
                        left join PROMOTORA_EVENTOS_PECUARIOS pe on pe.VINCULO_PROMOTORA_EVENTOS_PECUARIOS_ID = vpep2.ID
               where pe.ID is null);


-- 5) Apaga Anexos de Vínculo órfãos (que não são usados por nenhum vínculo)
delete
from ANEXO_VINCULO_PROMOTORA_EVENTOS_PECUARIOS avpep
where avpep.ID in (select avpep2.ID
                from ANEXO_VINCULO_PROMOTORA_EVENTOS_PECUARIOS avpep2
                         left join VINCULO_PROMOTORA_EVENTOS_PECUARIOS vpep on vpep.ANEXO_VINCULO_PROMOTORA_EVENTOS_PECUARIOS_ID = avpep2.ID
                where vpep.ID is null);