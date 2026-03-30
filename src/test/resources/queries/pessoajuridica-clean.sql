-- 1. apaga meios de contato
delete
from MEIO_CONTATO_PESSOA mcp using PESSOA p, PESSOA_JURIDICA pj
where mcp.PESSOA_ID = p.ID
  and pj.ID = p.ID
  and pj.CNPJ = ':id';

-- 2. apaga o vínculo com o estabelecimento
delete
from PESSOA_ESTABELECIMENTO_AGROPECUARIO pea
    using PESSOA p, PESSOA_JURIDICA pj
where pea.PESSOA_ID = p.ID
  and pj.ID = p.ID
  and pj.CNPJ = ':id';


-- 3. apaga meios de contato
delete
from MEIO_CONTATO_PESSOA mcpn using PESSOA p, PESSOA_JURIDICA pj
where mcpn.PESSOA_ID = p.ID
  and pj.ID = p.ID
  and pj.CNPJ = ':id';

-- 4. apaga usuário
delete
from USUARIO
where CPF = ':id';

-- 5. apaga anexos vinculados à pessoa
delete
from ANEXO_PESSOA ap using PESSOA p, PESSOA_JURIDICA pj
where ap.PESSOA_ID = p.ID
  and pj.ID = p.ID
  and pj.CNPJ = ':id';

-- 6. apaga a pessoa jurídica e depois a pessoa
with PESSOA_JURIDICA_NOVO_CHILD as (
    delete
        from PESSOA_JURIDICA pj
            where pj.CNPJ = ':id' returning pj.ID)
delete
from PESSOA
where ID in (select ID from PESSOA_JURIDICA_NOVO_CHILD);

-- 7. apaga endereços
delete
from ENDERECO
where ID in (select p.ENDERECO_POSTAL_ID
             from PESSOA p
                 join PESSOA_JURIDICA pj on pj.ID = p.ID
             where pj.CNPJ = ':id');