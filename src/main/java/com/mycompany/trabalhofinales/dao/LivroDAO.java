/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trabalhofinales.dao;

import com.mycompany.trabalhofinales.model.Livro;
import com.mycompany.trabalhofinales.model.Titulo;
import com.mycompany.trabalhofinales.model.Item;
import com.mycompany.trabalhofinales.util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;

public class LivroDAO {
    
    public void salvar(Livro livro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(livro);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao salvar livro", e);
        } finally {
            em.close();
        }
    }
    
    public void atualizar(Livro livro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = null;
        
        try {
            tx = em.getTransaction();
            tx.begin();
            em.merge(livro);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao atualizar livro", e);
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
            
            Livro livro = buscarPorCodigo(codigo);
            if (livro != null) {
                em.remove(livro);
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao deletar livro", e);
        } finally {
            em.close();
        }
    }
    
    public Livro buscarPorCodigo(int codigo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Assumindo que Livro tem um campo 'codigo'
            return em.createQuery(
                "SELECT l FROM Livro l WHERE l.codigo = :codigo", Livro.class)
                .setParameter("codigo", codigo)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
    
    public Livro buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Livro.class, id);
        } finally {
            em.close();
        }
    }
    
    public List<Livro> buscarPorTitulo(int codigoTitulo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Buscar título primeiro
            TituloDAO tituloDAO = new TituloDAO();
            Titulo titulo = tituloDAO.buscarPorCodigo(codigoTitulo);
            
            if (titulo == null) {
                return List.of();
            }
            
            return em.createQuery(
                "SELECT l FROM Livro l WHERE l.titulo = :titulo", Livro.class)
                .setParameter("titulo", titulo)
                .getResultList();
        } catch (Exception e) {
            return List.of();
        } finally {
            em.close();
        }
    }
    
    public List<Livro> listarDisponiveis() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT l FROM Livro l WHERE l.disponivel = true", Livro.class)
                .getResultList();
        } finally {
            em.close();
        }
    }
    
    public List<Livro> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT l FROM Livro l", Livro.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    
    public boolean estaDisponivel(int codigoLivro) {
        Livro livro = buscarPorCodigo(codigoLivro);
        if (livro == null) {
            return false;
        }
        
        // Verificar se livro está disponível e não possui empréstimo ativo
        if (!livro.isDisponivel()) {
            return false;
        }
        
        // Verificar se existe item ativo para este livro
        ItemDAO itemDAO = new ItemDAO();
        Item itemAtivo = itemDAO.buscarAtivoPorLivro(codigoLivro);
        
        return itemAtivo == null;
    }
}
