import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import Gerenciar from '../../src/view/Gerenciar';
import { BrowserRouter } from 'react-router-dom';

const renderWithRouter = (ui: React.ReactElement) => {
  return render(<BrowserRouter>{ui}</BrowserRouter>);
};

describe('Componente Gerenciar', () => {
    beforeEach(() => {
        globalThis.fetch = vi.fn().mockImplementation((url) => {
             if (url.includes('/api/reservas')) {
                return Promise.resolve({
                    ok: true,
                    json: async () => ({
                        content: [
                            { 
                                id: 1, 
                                quadraNome: 'Arena Leste',
                                usuarioNome: 'João', 
                                dataHoraInicio: '2026-05-10T10:00:00',
                                dataHoraFim: '2026-05-10T12:00:00',
                                valorTotal: 200,
                                status: 'AGENDADA'
                            }
                        ],
                        totalPages: 1
                    })
                });
             }
             if (url.includes('/api/quadras')) {
                 return Promise.resolve({ 
                     ok: true, 
                     json: async () => ({ 
                         content: [],
                         totalPages: 1 
                     }) 
                 });
             }
             if (url.includes('/api/usuarios')) {
                 return Promise.resolve({ 
                     ok: true, 
                     json: async () => ({ 
                         content: [],
                         totalPages: 1 
                     }) 
                 });
             }
             return Promise.resolve({ ok: true, json: async () => ({ content: [], totalPages: 1 }) });
        });
    });

    afterEach(() => {
        vi.clearAllMocks();
    });

    it('renderiza o título da tela de gerenciamento', async () => {
        renderWithRouter(<Gerenciar />);
        
        await waitFor(() => {
            expect(screen.getByRole('heading', { level: 2, name: /Painel de Gerenciamento Geral/i })).toBeInTheDocument();
        });
    });

    it('carrega e renderiza a lista de reservas do backend na tabela', async () => {
        renderWithRouter(<Gerenciar />);
        
        await waitFor(() => {
            expect(screen.getByText(/AGENDADA/i)).toBeInTheDocument();
        }, { timeout: 3000 });
    });

    it('mostra o motivo quando a exclusão é recusada', async () => {
        const buscar = globalThis.fetch;
        globalThis.fetch = vi.fn().mockImplementation((url, opcoes) =>
            opcoes?.method === 'DELETE'
                ? Promise.resolve({ ok: false, json: async () => ({ mensagem: 'Há reservas vinculadas' }) })
                : buscar(url)
        );
        renderWithRouter(<Gerenciar />);

        const linha = (await screen.findByText('Arena Leste')).closest('tr')!;
        const botoes = within(linha).getAllByRole('button');
        await userEvent.click(botoes[botoes.length - 1]);
        await userEvent.click(screen.getByRole('button', { name: 'Confirmar' }));

        expect(await screen.findByText('Há reservas vinculadas')).toBeInTheDocument();
    });
});
