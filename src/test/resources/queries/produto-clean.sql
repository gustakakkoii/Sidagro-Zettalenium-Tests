delete
from PRODUTO_AREA_ATUACAO paa
    using PRODUTO p
where paa.PRODUTO_ID = p.ID
    and p.NOME = ':id';

delete
from PRODUTO_CLASSIFICACAO_PRODUTIVA pca
    using PRODUTO p
where pca.PRODUTO_ID = p.ID
    and p.NOME = ':id';

delete
from PRODUTO p
where p.NOME = ':id';