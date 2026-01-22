/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trabalhofinales.dao;

import com.mycompany.trabalhofinales.model.Emprestimo;
import com.mycompany.trabalhofinales.model.Aluno;
import com.mycompany.trabalhofinales.model.Item;
import com.mycompany.trabalhofinales.model.Livro;
import com.mycompany.trabalhofinales.util.JPAUtil;
import java.util.ArrayList;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.Date;
import java.util.List;
import javax.persistence.NoResultException;

public class EmprestimoDAO {

    public void salvar(Emprestimo emprestimo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(emprestimo);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao salvar empréstimo", e);
        } finally {
            em.close();
        }
    }

    public void atualizar(Emprestimo emprestimo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();
            em.merge(emprestimo);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao atualizar empréstimo", e);
        } finally {
            em.close();
        }
    }

    public void deletar(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();

            Emprestimo emprestimo = em.find(Emprestimo.class, id);
            if (emprestimo != null) {
                // Primeiro deletar os itens associados
                ItemDAO itemDAO = new ItemDAO();
                for (Item item : emprestimo.getItens()) {
                    itemDAO.deletar(item.getId());
                }

                em.remove(emprestimo);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao deletar empréstimo", e);
        } finally {
            em.close();
        }
    }

    public Emprestimo buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Emprestimo.class, id);
        } finally {
            em.close();
        }
    }

    public List<Emprestimo> buscarPorAluno(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT e FROM Emprestimo e "
                    + "LEFT JOIN FETCH e.aluno "
                    + "LEFT JOIN FETCH e.itens i "
                    + "LEFT JOIN FETCH i.livro l "
                    + "LEFT JOIN FETCH l.titulo "
                    + "WHERE e.aluno.RA = :ra", Emprestimo.class)
                    .setParameter("ra", ra)
                    .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }

    public List<Emprestimo> buscarAtivosPorAluno(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT e FROM Emprestimo e "
                    + "LEFT JOIN FETCH e.aluno "
                    + "LEFT JOIN FETCH e.itens i "
                    + "LEFT JOIN FETCH i.livro l "
                    + "LEFT JOIN FETCH l.titulo "
                    + "WHERE e.aluno.RA = :ra "
                    + "AND e.dataDevolucao IS NULL", Emprestimo.class)
                    .setParameter("ra", ra)
                    .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }

    public Emprestimo buscarAtivoPorLivro(int codigoLivro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT e FROM Emprestimo e "
                    + "LEFT JOIN FETCH e.itens i "
                    + "LEFT JOIN FETCH i.livro l "
                    + "LEFT JOIN FETCH e.aluno "
                    + "WHERE l.codigo = :codigoLivro "
                    + "AND i.dataDevolucao IS NULL "
                    + "AND e.dataDevolucao IS NULL", Emprestimo.class)
                    .setParameter("codigoLivro", codigoLivro)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            System.err.println("Erro ao buscar empréstimo ativo: " + e.getMessage());
            return null;
        } finally {
            em.close();
        }
    }

    public List<Emprestimo> listarAtrasados() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Date hoje = new Date();
            return em.createQuery(
                    "SELECT e FROM Emprestimo e WHERE e.dataPrevista < :hoje "
                    + "AND e.dataDevolucao IS NULL", Emprestimo.class)
                    .setParameter("hoje", hoje)
                    .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }

    public List<Emprestimo> listarTodos() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
        List<Emprestimo> resultado = em.createQuery(
            "SELECT DISTINCT e FROM Emprestimo e " +
            "LEFT JOIN FETCH e.aluno " +
            "LEFT JOIN FETCH e.itens i " +
            "LEFT JOIN FETCH i.livro l " +
            "LEFT JOIN FETCH l.titulo " +
            "ORDER BY e.dataEmprestimo DESC", Emprestimo.class)
            .getResultList();
        
        return resultado;
        
    } catch (Exception e) {
        System.err.println("Erro ao listar todos os empréstimos: " + e.getMessage());
        e.printStackTrace();
        return new ArrayList<>();
    } finally {
        em.close();
    }
}

    public int contarEmprestimosAtivosPorAluno(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                    "SELECT COUNT(e) FROM Emprestimo e WHERE e.aluno.RA = :ra "
                    + "AND e.dataDevolucao IS NULL", Long.class)
                    .setParameter("ra", ra)
                    .getSingleResult();

            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            return 0;
        } finally {
            em.close();
        }
    }

    public boolean alunoPodeEmprestar(String ra, int quantidadeLivros) {
        AlunoDAO alunoDAO = new AlunoDAO();

        // 1. Verificar se aluno existe
        Aluno aluno = alunoDAO.buscarPorRA(ra);
        if (aluno == null) {
            return false;
        }

        // 2. Verificar débitos
        if (alunoDAO.verificarDebitos(ra)) {
            return false;
        }

        // 3. Verificar limite de empréstimos (se houver regra)
        int emprestimosAtivos = contarEmprestimosAtivosPorAluno(ra);
        // Exemplo: limite de 5 livros por aluno
        if (emprestimosAtivos + quantidadeLivros > 5) {
            return false;
        }

        return true;
    }

    public Emprestimo realizarEmprestimo(String ra, List<Integer> codigosLivros) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();

            // 1. Verificar aluno
            AlunoDAO alunoDAO = new AlunoDAO();
            Aluno aluno = alunoDAO.buscarPorRA(ra);
            if (aluno == null) {
                throw new RuntimeException("Aluno não encontrado: " + ra);
            }

            // 2. Verificar se pode emprestar
            if (!alunoPodeEmprestar(ra, codigosLivros.size())) {
                throw new RuntimeException("Aluno não pode realizar empréstimo");
            }

            // 3. Buscar e verificar livros
            LivroDAO livroDAO = new LivroDAO();
            ItemDAO itemDAO = new ItemDAO();

            Emprestimo emprestimo = new Emprestimo();
            emprestimo.setAluno(aluno);
            emprestimo.setDataEmprestimo(new Date());

            for (Integer codigo : codigosLivros) {
                Livro livro = livroDAO.buscarPorCodigo(codigo);
                if (livro == null) {
                    throw new RuntimeException("Livro não encontrado: " + codigo);
                }

                // Verificar se livro está disponível
                Item itemAtivo = itemDAO.buscarAtivoPorLivro(codigo);
                if (itemAtivo != null) {
                    throw new RuntimeException("Livro já emprestado: " + codigo);
                }

                // Criar item
                Item item = new Item(livro);
                item.setEmprestimo(emprestimo);
                emprestimo.getItens().add(item);
            }

            // 4. Calcular data de devolução
            emprestimo.calculaDataDevolucao();

            // 5. Salvar
            em.persist(emprestimo);
            tx.commit();

            return emprestimo;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao realizar empréstimo: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public boolean devolverLivro(int codigoLivro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();

            // 1. Primeiro, buscar o LIVRO
            Livro livro = em.createQuery(
                    "SELECT l FROM Livro l WHERE l.codigo = :codigo", Livro.class)
                    .setParameter("codigo", codigoLivro)
                    .getSingleResult();

            if (livro == null) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                return false;
            }

            // 2. Buscar o ITEM ativo para este livro
            Item item = em.createQuery(
                    "SELECT i FROM Item i "
                    + "WHERE i.livro.codigo = :codigoLivro "
                    + "AND i.dataDevolucao IS NULL", Item.class)
                    .setParameter("codigoLivro", codigoLivro)
                    .setMaxResults(1)
                    .getSingleResult();

            if (item == null) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                return false;
            }

            // 3. Buscar o EMPRÉSTIMO associado ao item
            Emprestimo emprestimo = item.getEmprestimo();

            // 4. Carregar os itens do empréstimo (se necessário)
            // Forçar o carregamento da coleção lazy
            if (!em.contains(emprestimo)) {
                emprestimo = em.merge(emprestimo);
            }
            emprestimo.getItens().size(); // Força o carregamento

            // 5. Marcar item como devolvido
            item.setDataDevolucao(new Date());
            em.merge(item);

            // 6. Marcar livro como disponível
            livro.setDisponivel(true);
            em.merge(livro);

            // 7. Verificar se todos os itens foram devolvidos
            boolean todosDevolvidos = true;
            for (Item i : emprestimo.getItens()) {
                if (i.getDataDevolucao() == null) {
                    todosDevolvidos = false;
                    break;
                }
            }

            // 8. Se todos devolvidos, marcar empréstimo como finalizado
            if (todosDevolvidos) {
                emprestimo.setDataDevolucao(new Date());
            }

            // 9. Salvar alterações
            em.merge(emprestimo);

            tx.commit();
            return true;

        } catch (NoResultException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            return false;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Erro ao devolver livro: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
    
    
    public List<Emprestimo> listarVerdadeiramenteAtivos() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
        return em.createQuery(
            "SELECT DISTINCT e FROM Emprestimo e " +
            "LEFT JOIN FETCH e.aluno " +
            "LEFT JOIN FETCH e.itens i " +
            "LEFT JOIN FETCH i.livro l " +
            "LEFT JOIN FETCH l.titulo " +
            "WHERE e.dataDevolucao IS NULL " +
            "AND EXISTS (SELECT 1 FROM Item it WHERE it.emprestimo = e AND it.dataDevolucao IS NULL) " +
            "ORDER BY e.dataEmprestimo DESC", Emprestimo.class)
            .getResultList();
    } finally {
        em.close();
    }
}
}
