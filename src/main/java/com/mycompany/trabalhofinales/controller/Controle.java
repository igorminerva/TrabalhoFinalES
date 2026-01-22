package com.mycompany.trabalhofinales.controller;

import com.mycompany.trabalhofinales.dao.*;
import com.mycompany.trabalhofinales.model.*;
import com.mycompany.trabalhofinales.service.EmprestimoService;
import com.mycompany.trabalhofinales.util.JPAUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;

public class Controle {

    private final AlunoDAO alunoDAO;
    private final LivroDAO livroDAO;
    private final EmprestimoDAO emprestimoDAO;
    private final DebitoDAO debitoDAO;
    private final EmprestimoService emprestimoService;

    public Controle() {
        this.alunoDAO = new AlunoDAO();
        this.livroDAO = new LivroDAO();
        this.emprestimoDAO = new EmprestimoDAO();
        this.debitoDAO = new DebitoDAO();
        this.emprestimoService = new EmprestimoService();
    }

    // ========== MÉTODOS DE EMPRÉSTIMO ==========
    public ResultadoEmprestimo emprestar(String raAluno, List<Integer> codigosLivros) {
        ResultadoEmprestimo resultado = new ResultadoEmprestimo();

        try {
            // 1. Validar aluno
            Aluno aluno = alunoDAO.buscarPorRA(raAluno);
            if (aluno == null) {
                resultado.setSucesso(false);
                resultado.setMensagem("Aluno não encontrado: " + raAluno);
                return resultado;
            }

            // 2. Verificar se aluno pode emprestar
            if (!alunoDAO.podeEmprestar(raAluno)) {
                resultado.setSucesso(false);
                resultado.setMensagem("Aluno não pode realizar empréstimo. Verifique débitos pendentes.");
                return resultado;
            }

            // 3. Validar livros
            List<Livro> livrosValidos = new ArrayList<>();
            List<String> livrosInvalidos = new ArrayList<>();

            for (Integer codigo : codigosLivros) {
                Livro livro = livroDAO.buscarPorCodigo(codigo);
                if (livro == null) {
                    livrosInvalidos.add("Livro não encontrado: " + codigo);
                    continue;
                }

                if (livro.verificaLivro()) { // Se for exemplar da biblioteca
                    livrosInvalidos.add("Livro é exemplar da biblioteca (não pode ser emprestado): " + codigo);
                    continue;
                }

                if (!livro.isDisponivel()) {
                    livrosInvalidos.add("Livro não disponível: " + codigo);
                    continue;
                }

                livrosValidos.add(livro);
            }

            // 4. Verificar se há pelo menos um livro válido
            if (livrosValidos.isEmpty()) {
                resultado.setSucesso(false);
                resultado.setMensagem("Nenhum livro válido para empréstimo.");
                resultado.setLivrosInvalidos(livrosInvalidos);
                return resultado;
            }

            // 5. Realizar empréstimo usando Service (Padrão GRASP: Creator + Expert)
            Emprestimo emprestimo = emprestimoService.realizarEmprestimo(aluno, livrosValidos);

            if (emprestimo != null) {
                resultado.setSucesso(true);
                resultado.setMensagem("Empréstimo realizado com sucesso!");
                resultado.setEmprestimo(emprestimo);
                resultado.setLivrosEmprestados(livrosValidos.size());
                resultado.setDataDevolucao(emprestimo.getDataPrevista());

                // Adicionar informações dos livros inválidos (se houver)
                if (!livrosInvalidos.isEmpty()) {
                    resultado.setLivrosInvalidos(livrosInvalidos);
                }
            } else {
                resultado.setSucesso(false);
                resultado.setMensagem("Erro ao realizar empréstimo.");
            }

        } catch (Exception e) {
            resultado.setSucesso(false);
            resultado.setMensagem("Erro: " + e.getMessage());
            e.printStackTrace();
        }

        return resultado;
    }

    // Versão sobrecarregada para compatibilidade com código antigo
    public boolean emprestar(String aluno, int[] prazos, int num) {
        // Converter parâmetros antigos para nova estrutura
        List<Integer> codigosLivros = new ArrayList<>();
        for (int i = 0; i < num && i < prazos.length; i++) {
            codigosLivros.add(prazos[i]);
        }

        ResultadoEmprestimo resultado = emprestar(aluno, codigosLivros);
        return resultado.isSucesso();
    }

    // ========== MÉTODOS DE DEVOLUÇÃO ==========
    public ResultadoDevolucao devolver(int codigoLivro) {
        ResultadoDevolucao resultado = new ResultadoDevolucao();

        try {
            // 1. Buscar livro
            Livro livro = livroDAO.buscarPorCodigo(codigoLivro);
            if (livro == null) {
                resultado.setSucesso(false);
                resultado.setMensagem("Livro não encontrado: " + codigoLivro);
                return resultado;
            }

            // 2. Buscar empréstimo ativo PARA PASSAR AO SERVICE
            Emprestimo emprestimo = emprestimoDAO.buscarAtivoPorLivro(codigoLivro);
            if (emprestimo == null) {
                System.out.println("DEBUG: Nenhum empréstimo ativo encontrado para livro código " + codigoLivro);
                resultado.setSucesso(false);
                resultado.setMensagem("Nenhum empréstimo ativo encontrado para este livro.");
                return resultado;
            }

            System.out.println("DEBUG: Empréstimo ativo encontrado: ID " + emprestimo.getId() + " para livro " + codigoLivro);

            // 3. Realizar devolução usando Service
            boolean sucesso = emprestimoService.devolverLivro(emprestimo, livro);

            if (sucesso) {
                resultado.setSucesso(true);
                resultado.setMensagem("Livro devolvido com sucesso!");
                resultado.setLivro(livro);
                resultado.setAluno(emprestimo.getAluno());

                // 4. Calcular multa DENTRO do DAO (não chamar emprestimo.calcularMulta() aqui!)
                float multa = calcularMultaParaEmprestimo(emprestimo.getId());

                if (multa > 0) {
                    resultado.setMultaAplicada(true);
                    resultado.setValorMulta(multa);

                    // Gerar débito
                    Debito debito = new Debito(
                            emprestimo.getAluno().getRA().hashCode(),
                            multa,
                            "Multa por atraso na devolução"
                    );
                    debito.setEmprestimo(emprestimo);
                    debito.setAluno(emprestimo.getAluno());
                    debitoDAO.salvar(debito);

                    resultado.setMensagem(resultado.getMensagem()
                            + String.format(" Multa aplicada: R$ %.2f", multa));
                }
            } else {
                resultado.setSucesso(false);
                resultado.setMensagem("Erro ao processar devolução.");
            }

        } catch (Exception e) {
            resultado.setSucesso(false);
            resultado.setMensagem("Erro: " + e.getMessage());
            e.printStackTrace();
        }

        return resultado;
    }

// Método auxiliar para calcular multa
    private float calcularMultaParaEmprestimo(Long emprestimoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Emprestimo emp = em.createQuery(
                    "SELECT e FROM Emprestimo e WHERE e.id = :id", Emprestimo.class)
                    .setParameter("id", emprestimoId)
                    .getSingleResult();

            // Verificar atraso diretamente
            if (emp.getDataDevolucao() == null
                    && emp.getDataPrevista().before(new Date())) {

                long diff = new Date().getTime() - emp.getDataPrevista().getTime();
                long diasAtraso = diff / (1000 * 60 * 60 * 24);
                return diasAtraso > 0 ? diasAtraso * 2.0f : 0.0f;
            }
            return 0.0f;
        } catch (Exception e) {
            return 0.0f;
        } finally {
            em.close();
        }
    }

    // ========== MÉTODOS DE CADASTRO ==========

    public ResultadoCadastro cadastrarAluno(String ra, String nome) {
        ResultadoCadastro resultado = new ResultadoCadastro();

        try {
            // Verificar se aluno já existe
            Aluno alunoExistente = alunoDAO.buscarPorRA(ra);
            if (alunoExistente != null) {
                resultado.setSucesso(false);
                resultado.setMensagem("Aluno já cadastrado com este RA: " + ra);
                return resultado;
            }

            // Criar novo aluno
            Aluno aluno = new Aluno(ra);
            aluno.setNome(nome);

            // Salvar no banco
            alunoDAO.salvar(aluno);

            resultado.setSucesso(true);
            resultado.setMensagem("Aluno cadastrado com sucesso!");
            resultado.setObjeto(aluno);

        } catch (Exception e) {
            resultado.setSucesso(false);
            resultado.setMensagem("Erro ao cadastrar aluno: " + e.getMessage());
        }

        return resultado;
    }

    public ResultadoCadastro cadastrarLivro(int codigo, String isbn, String titulo, String autor, int prazo) {
        ResultadoCadastro resultado = new ResultadoCadastro();

        try {
            // Verificar se livro já existe
            Livro livroExistente = livroDAO.buscarPorCodigo(codigo);
            if (livroExistente != null) {
                resultado.setSucesso(false);
                resultado.setMensagem("Livro já cadastrado com este código: " + codigo);
                return resultado;
            }

            // Criar título
            Titulo novoTitulo = new Titulo();
            novoTitulo.setIsbn(isbn);
            novoTitulo.setNome(titulo);
            novoTitulo.setAutor(autor);
            novoTitulo.setPrazo(prazo);

            // Criar livro
            Livro livro = new Livro(codigo, novoTitulo);

            // Salvar no banco
            livroDAO.salvar(livro);

            resultado.setSucesso(true);
            resultado.setMensagem("Livro cadastrado com sucesso!");
            resultado.setObjeto(livro);

        } catch (Exception e) {
            resultado.setSucesso(false);
            resultado.setMensagem("Erro ao cadastrar livro: " + e.getMessage());
        }

        return resultado;
    }

    // ========== MÉTODOS DE CONSULTA ==========
    public List<Aluno> listarAlunos() {
        return alunoDAO.listarTodos();
    }

    public List<Livro> listarLivrosDisponiveis() {
        return livroDAO.listarDisponiveis();
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        List<Emprestimo> ativos = emprestimoDAO.listarVerdadeiramenteAtivos();
        System.out.println("DEBUG: listarEmprestimosAtivos() retornou " + ativos.size() + " empréstimos ativos");
        for (Emprestimo e : ativos) {
            System.out.println("DEBUG: Empréstimo ID " + e.getId() + ", Aluno: " + e.getAluno().getNome() + ", Data: " + e.getDataEmprestimo());
        }
        return ativos;
    }

    public List<Emprestimo> listarEmprestimosAtrasados() {
        return emprestimoDAO.listarAtrasados();
    }

    public List<Debito> listarDebitosPendentes(String raAluno) {
        return debitoDAO.buscarPendentesPorAluno(raAluno);
    }

    public Aluno consultarAluno(String ra) {
        return alunoDAO.buscarPorRA(ra);
    }

    public Livro consultarLivro(int codigo) {
        return livroDAO.buscarPorCodigo(codigo);
    }

    // ========== MÉTODOS DE RELATÓRIO ==========
    public String gerarRelatorioEmprestimos() {
        StringBuilder relatorio = new StringBuilder();
        relatorio.append("=== RELATÓRIO DE EMPRÉSTIMOS ===\n\n");

        List<Emprestimo> emprestimos = emprestimoDAO.listarTodos();
        int total = emprestimos.size();
        int ativos = 0;
        int atrasados = 0;

        for (Emprestimo emp : emprestimos) {
            if (emp.getDataDevolucao() == null) {
                ativos++;
                if (emp.estaAtrasado()) {
                    atrasados++;
                }
            }
        }

        relatorio.append(String.format("Total de empréstimos: %d\n", total));
        relatorio.append(String.format("Empréstimos ativos: %d\n", ativos));
        relatorio.append(String.format("Empréstimos atrasados: %d\n", atrasados));
        relatorio.append(String.format("Empréstimos finalizados: %d\n", total - ativos));

        return relatorio.toString();
    }

    // ========== CLASSES DE RESULTADO (DTOs) ==========
    public static class ResultadoEmprestimo {

        private boolean sucesso;
        private String mensagem;
        private Emprestimo emprestimo;
        private int livrosEmprestados;
        private java.util.Date dataDevolucao;
        private List<String> livrosInvalidos;

        // Getters e Setters
        public boolean isSucesso() {
            return sucesso;
        }

        public void setSucesso(boolean sucesso) {
            this.sucesso = sucesso;
        }

        public String getMensagem() {
            return mensagem;
        }

        public void setMensagem(String mensagem) {
            this.mensagem = mensagem;
        }

        public Emprestimo getEmprestimo() {
            return emprestimo;
        }

        public void setEmprestimo(Emprestimo emprestimo) {
            this.emprestimo = emprestimo;
        }

        public int getLivrosEmprestados() {
            return livrosEmprestados;
        }

        public void setLivrosEmprestados(int livrosEmprestados) {
            this.livrosEmprestados = livrosEmprestados;
        }

        public java.util.Date getDataDevolucao() {
            return dataDevolucao;
        }

        public void setDataDevolucao(java.util.Date dataDevolucao) {
            this.dataDevolucao = dataDevolucao;
        }

        public List<String> getLivrosInvalidos() {
            return livrosInvalidos;
        }

        public void setLivrosInvalidos(List<String> livrosInvalidos) {
            this.livrosInvalidos = livrosInvalidos;
        }
    }

    public static class ResultadoDevolucao {

        private boolean sucesso;
        private String mensagem;
        private Livro livro;
        private Aluno aluno;
        private boolean multaAplicada;
        private float valorMulta;

        // Getters e Setters
        public boolean isSucesso() {
            return sucesso;
        }

        public void setSucesso(boolean sucesso) {
            this.sucesso = sucesso;
        }

        public String getMensagem() {
            return mensagem;
        }

        public void setMensagem(String mensagem) {
            this.mensagem = mensagem;
        }

        public Livro getLivro() {
            return livro;
        }

        public void setLivro(Livro livro) {
            this.livro = livro;
        }

        public Aluno getAluno() {
            return aluno;
        }

        public void setAluno(Aluno aluno) {
            this.aluno = aluno;
        }

        public boolean isMultaAplicada() {
            return multaAplicada;
        }

        public void setMultaAplicada(boolean multaAplicada) {
            this.multaAplicada = multaAplicada;
        }

        public float getValorMulta() {
            return valorMulta;
        }

        public void setValorMulta(float valorMulta) {
            this.valorMulta = valorMulta;
        }
    }

    public static class ResultadoCadastro {

        private boolean sucesso;
        private String mensagem;
        private Object objeto;

        // Getters e Setters
        public boolean isSucesso() {
            return sucesso;
        }

        public void setSucesso(boolean sucesso) {
            this.sucesso = sucesso;
        }

        public String getMensagem() {
            return mensagem;
        }

        public void setMensagem(String mensagem) {
            this.mensagem = mensagem;
        }

        public Object getObjeto() {
            return objeto;
        }

        public void setObjeto(Object objeto) {
            this.objeto = objeto;
        }
    }

    public void debugSistema() {
        System.out.println("\n=== DEBUG DO SISTEMA ===");

        // 1. Verificar alunos
        System.out.println("\n1. ALUNOS:");
        List<Aluno> alunos = alunoDAO.listarTodos();
        System.out.println("Total de alunos: " + alunos.size());
        for (Aluno a : alunos) {
            System.out.println("  - " + a.getRA() + " - " + a.getNome());
        }

        // 2. Verificar livros
        System.out.println("\n2. LIVROS:");
        List<Livro> livros = livroDAO.listarTodos();
        System.out.println("Total de livros: " + livros.size());
        for (Livro l : livros) {
            System.out.println("  - Código: " + l.getCodigo()
                    + ", Título: " + l.getTitulo().getNome()
                    + ", Disponível: " + l.isDisponivel());
        }

        // 3. Verificar TODOS os empréstimos
        System.out.println("\n3. TODOS OS EMPRÉSTIMOS:");
        List<Emprestimo> todosEmprestimos = emprestimoDAO.listarTodos();
        System.out.println("Total de empréstimos no banco: " + (todosEmprestimos != null ? todosEmprestimos.size() : "null"));

        if (todosEmprestimos != null) {
            for (Emprestimo e : todosEmprestimos) {
                System.out.println("\n  Empréstimo ID: " + e.getId());
                System.out.println("    Aluno: " + (e.getAluno() != null ? e.getAluno().getNome() : "null"));
                System.out.println("    Data empréstimo: " + e.getDataEmprestimo());
                System.out.println("    Data prevista: " + e.getDataPrevista());
                System.out.println("    Data devolução: " + e.getDataDevolucao());
                System.out.println("    Está ativo? " + (e.getDataDevolucao() == null ? "SIM" : "NÃO"));

                if (e.getItens() != null) {
                    System.out.println("    Itens: " + e.getItens().size());
                    for (Item item : e.getItens()) {
                        System.out.println("      - Livro: "
                                + (item.getLivro() != null
                                ? item.getLivro().getCodigo() + " - "
                                + item.getLivro().getTitulo().getNome() : "null")
                                + ", Devolvido: " + (item.getDataDevolucao() != null ? "SIM" : "NÃO"));
                    }
                } else {
                    System.out.println("    Itens: null ou vazio");
                }
            }
        }

        // 4. Verificar empréstimos ativos (método do controller)
        System.out.println("\n4. EMPRÉSTIMOS ATIVOS (via listarEmprestimosAtivos()):");
        List<Emprestimo> ativos = listarEmprestimosAtivos();
        System.out.println("Total ativos: " + ativos.size());
        for (Emprestimo e : ativos) {
            System.out.println("  - ID: " + e.getId()
                    + ", Aluno: " + (e.getAluno() != null ? e.getAluno().getNome() : "null"));
        }

        // 5. Verificar método listarTodos() do DAO
        System.out.println("\n5. DAO.listarTodos() retorna: "
                + (emprestimoDAO.listarTodos() != null ? emprestimoDAO.listarTodos().size() : "null") + " empréstimos");

        System.out.println("\n=== FIM DEBUG ===");
    }
}
