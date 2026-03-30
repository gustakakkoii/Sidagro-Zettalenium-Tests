delete from ANEXO_CERTIFICADORA_SISBOV acs
    using CERTIFICADORA_SISBOV cs
        join PESSOA_JURIDICA pj on pj.ID = cs.PESSOA_JURIDICA_ID
where acs.CERTIFICADORA_SISBOV_ID = cs.ID
    and pj.CNPJ = ':id';


delete from CERTIFICADORA_SISBOV cs
    using PESSOA_JURIDICA pj
where cs.PESSOA_JURIDICA_ID = pj.ID
    and pj.CNPJ = ':id';
