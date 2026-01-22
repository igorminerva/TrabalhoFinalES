/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trabalhofinales.dao;

import com.mycompany.trabalhofinales.model.Debito;
import com.mycompany.trabalhofinales.util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;

public class DebitoDAO {
    
    public void salvar(Debito debito) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(debito);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao salvar débito", e);
        } finally {
            em.close();
        }
    }
    
    public void atualizar(Debito debito) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.merge(debito);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao atualizar débito", e);
        } finally {
            em.close();
        }
    }
    
    public void deletar(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            
            Debito debito = em.find(Debito.class, id);
            if (debito != null) {
                em.remove(debito);
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao deletar débito", e);
        } finally {
            em.close();
        }
    }
    
    public Debito buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Debito.class, id);
        } finally {
            em.close();
        }
    }
    
    public List<Debito> buscarPorAluno(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT d FROM Debito d WHERE d.aluno.RA = :ra", Debito.class)
                .setParameter("ra", ra)
                .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }
    
    public List<Debito> buscarPendentesPorAluno(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT d FROM Debito d WHERE d.aluno.RA = :ra AND d.pago = false", Debito.class)
                .setParameter("ra", ra)
                .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }
    
    public boolean temDebitosPendentes(String ra) {
        List<Debito> debitos = buscarPendentesPorAluno(ra);
        return !debitos.isEmpty();
    }
    
    public float calcularTotalDevido(String ra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Double total = em.createQuery(
                "SELECT SUM(d.valor) FROM Debito d WHERE d.aluno.RA = :ra AND d.pago = false", Double.class)
                .setParameter("ra", ra)
                .getSingleResult();
            
            return total != null ? total.floatValue() : 0.0f;
        } catch (Exception e) {
            return 0.0f;
        } finally {
            em.close();
        }
    }
    
    public List<Debito> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT d FROM Debito d", Debito.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
