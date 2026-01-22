/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trabalhofinales.dao;

import com.mycompany.trabalhofinales.model.Item;
import com.mycompany.trabalhofinales.model.Livro;
import com.mycompany.trabalhofinales.util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;

public class ItemDAO {
    
    public void salvar(Item item) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(item);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao salvar item", e);
        } finally {
            em.close();
        }
    }
    
    public void atualizar(Item item) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.merge(item);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao atualizar item", e);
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
            
            Item item = em.find(Item.class, id);
            if (item != null) {
                em.remove(item);
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao deletar item", e);
        } finally {
            em.close();
        }
    }
    
    public Item buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Item.class, id);
        } finally {
            em.close();
        }
    }
    
    public List<Item> buscarPorEmprestimo(Long emprestimoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT i FROM Item i WHERE i.emprestimo.id = :emprestimoId", Item.class)
                .setParameter("emprestimoId", emprestimoId)
                .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }
    
    public List<Item> buscarPorLivro(int codigoLivro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LivroDAO livroDAO = new LivroDAO();
            Livro livro = livroDAO.buscarPorCodigo(codigoLivro);
            
            if (livro == null) {
                return List.of();
            }
            
            return em.createQuery(
                "SELECT i FROM Item i WHERE i.livro = :livro", Item.class)
                .setParameter("livro", livro)
                .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }
    
    public Item buscarAtivoPorLivro(int codigoLivro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LivroDAO livroDAO = new LivroDAO();
            Livro livro = livroDAO.buscarPorCodigo(codigoLivro);
            
            if (livro == null) {
                return null;
            }
            
            // Buscar item com empréstimo ativo e data de devolução nula
            return em.createQuery(
                "SELECT i FROM Item i WHERE i.livro = :livro " +
                "AND i.emprestimo.dataDevolucao IS NULL " +
                "AND i.dataDevolucao IS NULL", Item.class)
                .setParameter("livro", livro)
                .setMaxResults(1)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
    
    public List<Item> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT i FROM Item i", Item.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    
    public void registrarDevolucao(Long itemId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            
            Item item = em.find(Item.class, itemId);
            if (item != null) {
                item.setDataDevolucao(new java.util.Date());
                em.merge(item);
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao registrar devolução do item", e);
        } finally {
            em.close();
        }
    }
}
