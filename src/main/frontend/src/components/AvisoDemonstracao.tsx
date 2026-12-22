import { useEffect, useState } from 'react';

const AvisoDemonstracao = () => {
  const [visivel, setVisivel] = useState(false);

  useEffect(() => {
    fetch('/api/configuracao')
      .then((resposta) => resposta.json())
      .then((configuracao) => setVisivel(configuracao.demonstracao === true))
      .catch(() => setVisivel(false));
  }, []);

  if (!visivel) return null;

  return (
    <div className="aviso-demonstracao" role="status">
      Site de demonstração: não use dados reais. Tudo o que você cadastrar fica visível para outros visitantes e é apagado a cada hora.
    </div>
  );
};

export default AvisoDemonstracao;
