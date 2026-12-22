import { render, screen, waitFor } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import AvisoDemonstracao from '../../src/components/AvisoDemonstracao';

const simularConfiguracao = (demonstracao: boolean) => {
    const fetchMock = vi.fn().mockResolvedValue({ json: async () => ({ demonstracao }) });
    vi.stubGlobal('fetch', fetchMock);
    return fetchMock;
};

describe('Componente AvisoDemonstracao', () => {
    afterEach(() => vi.unstubAllGlobals());

    it('mostra o aviso no site de demonstração', async () => {
        simularConfiguracao(true);
        render(<AvisoDemonstracao />);
        expect(await screen.findByRole('status')).toHaveTextContent('não use dados reais');
    });

    it('não mostra o aviso fora da demonstração', async () => {
        const fetchMock = simularConfiguracao(false);
        render(<AvisoDemonstracao />);
        await waitFor(() => expect(fetchMock).toHaveBeenCalled());
        expect(screen.queryByRole('status')).not.toBeInTheDocument();
    });
});
