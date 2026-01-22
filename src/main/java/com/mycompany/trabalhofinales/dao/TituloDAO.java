/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trabalhofinales.dao;

import com.mycompany.trabalhofinales.model.Titulo;
import com.mycompany.trabalhofinales.util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;

public class TituloDAO {
    
    public void salvar(Titulo titulo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(titulo);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao salvar título", e);
        } finally {
            em.close();
        }
    }
    
    public void atualizar(Titulo titulo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.merge(titulo);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao atualizar título", e);
        } finally {
            em.close();
        }
    }
    
    public void deletar(int codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            
            // Como Titulo não tem ID no seu modelo atual, vamos buscar pelo prazo/código
            // Você precisará ajustar isso quando adicionar @Id
            Titulo titulo = buscarPorCodigo(codigo);
            if (titulo != null) {
                em.remove(titulo);
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao deletar título", e);
        } finally {
            em.close();
        }
    }
    
    public Titulo buscarPorCodigo(int codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // ATENÇÃO: Como Titulo não tem ID na sua classe atual,
            // você precisa ajustar essa busca. Assumindo que o prazo é único
            return em.createQuery(
                "SELECT t FROM Titulo t WHERE t.prazo = :prazo", Titulo.class)
                .setParameter("prazo", codigo + 1) // Porque no seu construtor: this.prazo = codigo + 1
                .getSingleResult();
        } catch (Exception e) {
            return null; // Retorna null se não encontrar
        } finally {
            em.close();
        }
    }
    
    public List<Titulo> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM Titulo t", Titulo.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}