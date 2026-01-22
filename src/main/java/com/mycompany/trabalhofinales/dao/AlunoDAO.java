/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trabalhofinales.dao;

import com.mycompany.trabalhofinales.model.Aluno;
import com.mycompany.trabalhofinales.util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;

public class AlunoDAO {
    
    public void salvar(Aluno aluno) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(aluno);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao salvar aluno", e);
        } finally {
            em.close();
        }
    }
    
    public void atualizar(Aluno aluno) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.merge(aluno);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao atualizar aluno", e);
        } finally {
            em.close();
        }
    }
    
    public void deletar(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            
            Aluno aluno = buscarPorRA(ra);
            if (aluno != null) {
                em.remove(aluno);
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao deletar aluno", e);
        } finally {
            em.close();
        }
    }
    
    public Aluno buscarPorRA(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT a FROM Aluno a WHERE a.RA = :ra", Aluno.class)
                .setParameter("ra", ra)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
    
    public Aluno buscarPorNome(String nome) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT a FROM Aluno a WHERE a.nome = :nome", Aluno.class)
                .setParameter("nome", nome)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
    
    public List<Aluno> buscarPorParteNome(String parteNome) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT a FROM Aluno a WHERE a.nome LIKE :parte", Aluno.class)
                .setParameter("parte", "%" + parteNome + "%")
                .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }
    
    public List<Aluno> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT a FROM Aluno a ORDER BY a.nome", Aluno.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    
    public boolean verificarDebitos(String ra) {
        Aluno aluno = buscarPorRA(ra);
        if (aluno == null) {
            return false;
        }
        
        // Usar DebitoDAO para verificar débitos
        DebitoDAO debitoDAO = new DebitoDAO();
        return debitoDAO.temDebitosPendentes(ra);
    }
    
    public boolean podeEmprestar(String ra) {
        // Verifica se aluno existe e não tem débitos
        Aluno aluno = buscarPorRA(ra);
        if (aluno == null) {
            return false;
        }
        
        // Verificar débitos
        boolean temDebitos = verificarDebitos(ra);
        
        // Verificar limite de empréstimos (máximo 5 livros por aluno)
        EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
        int emprestimosAtivos = emprestimoDAO.contarEmprestimosAtivosPorAluno(ra);
        
        // Limite: 5 livros simultaneamente
        if (emprestimosAtivos >= 5) {
            return false;
        }
        
        return !temDebitos;
    }
}
