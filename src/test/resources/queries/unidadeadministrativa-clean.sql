-- 1. Exclui o meio de contato da  unidade
delete
from MEIO_CONTATO_UNIDADE_ADMINISTRATIVA mcua using UNIDADE_ADMINISTRATIVA ua
where mcua.UNIDADE_ADMINISTRATIVA_ID = ua.ID
  and ua.NOME = ':id';

-- 2. Exclui a unidade e salva o ID
with UNIDADE_REMOVIDA as (
    delete
        from UNIDADE_ADMINISTRATIVA ua
            where ua.NOME = ':id' returning ua.ENDERECO_ID as ID_ENDERECO_LIBERADO)

-- 3. Exclui o endereço que corresponde ao ID retornado
delete
from ENDERECO e
where e.ID in (select ID_ENDERECO_LIBERADO from UNIDADE_REMOVIDA);
