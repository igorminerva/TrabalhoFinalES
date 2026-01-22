package com.mycompany.trabalhofinales.service;

import com.mycompany.trabalhofinales.dao.*;
import com.mycompany.trabalhofinales.model.*;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class EmprestimoService {
    private EmprestimoDAO emprestimoDAO;
    
    public EmprestimoService() {
        this.emprestimoDAO = new EmprestimoDAO();
    }
    
    // Padrão GRASP: Creator - Service cria objetos complexos
    public Emprestimo realizarEmprestimo(Aluno aluno, List<Livro> livros) {
        if (aluno == null || livros == null || livros.isEmpty()) {
            return null;
        }
        
        try {
            // CORREÇÃO: Usar o DAO para salvar no banco
            // Extrair códigos dos livros
            List<Integer> codigosLivros = new ArrayList<>();
            for (Livro livro : livros) {
                codigosLivros.add(livro.getCodigo());
            }
            
            // Delegate para o DAO que já tem a lógica de persistência
            Emprestimo emprestimo = emprestimoDAO.realizarEmprestimo(aluno.getRA(), codigosLivros);
            
            return emprestimo;
            
        } catch (Exception e) {
            System.err.println("Erro no EmprestimoService: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // Padrão GRASP: Expert - Service sabe como processar devolução
    public boolean devolverLivro(Emprestimo emprestimo, Livro livro) {
        if (emprestimo == null || livro == null) {
            return false;
        }
        
        try {
            // CORREÇÃO: Usar o DAO para processar devolução
            boolean sucesso = emprestimoDAO.devolverLivro(livro.getCodigo());
            
            if (sucesso) {
                // Atualizar estado local também
                livro.setDisponivel(true);
                
                // Encontrar e marcar item como devolvido
                for (Item item : emprestimo.getItens()) {
                    if (item.getLivro().equals(livro) && item.getDataDevolucao() == null) {
                        item.setDataDevolucao(new Date());
                        break;
                    }
                }
                
                // Verificar se empréstimo está completo
                boolean todosDevolvidos = true;
                for (Item item : emprestimo.getItens()) {
                    if (item.getDataDevolucao() == null) {
                        todosDevolvidos = false;
                        break;
                    }
                }
                
                if (todosDevolvidos) {
                    emprestimo.setDataDevolucao(new Date());
                }
            }
            
            return sucesso;
            
        } catch (Exception e) {
            System.err.println("Erro ao devolver livro: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Padrão Strategy para cálculo de multa
    public float calcularMulta(Emprestimo emprestimo) {
        if (emprestimo == null || emprestimo.getDataDevolucao() != null) {
            return 0.0f;
        }
        
        Date hoje = new Date();
        if (hoje.after(emprestimo.getDataPrevista())) {
            long diff = hoje.getTime() - emprestimo.getDataPrevista().getTime();
            long diasAtraso = diff / (1000 * 60 * 60 * 24);
            
            // Aplicar estratégia de cálculo
            return calcularMultaPorDias(diasAtraso);
        }
        
        return 0.0f;
    }
    
    private float calcularMultaPorDias(long diasAtraso) {
        // Estratégia simples: R$ 2,00 por dia de atraso
        return diasAtraso * 2.0f;
    }
}