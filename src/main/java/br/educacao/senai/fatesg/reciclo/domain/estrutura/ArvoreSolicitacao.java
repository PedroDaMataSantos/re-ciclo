package br.educacao.senai.fatesg.reciclo.domain.estrutura;

import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArvoreSolicitacao {

    private No raiz;

    public void inserir(Solicitacao solicitacao) {
        raiz = inserir(raiz, solicitacao);
    }

    private No inserir(No no, Solicitacao solicitacao) {
        if (no == null) {
            return new No(solicitacao);
        }

        if (solicitacao.getId() < no.getId()) {
            no.setEsquerda(inserir(no.getEsquerda(), solicitacao));
        } else if (solicitacao.getId() > no.getId()) {
            no.setDireita(inserir(no.getDireita(), solicitacao));
        } else {
            return no;
        }

        atualizarAltura(no);
        int fator = fatorBalanceamento(no);

        if (fator > 1) {
            if (fatorBalanceamento(no.getEsquerda()) < 0) {
                no.setEsquerda(rotacionarEsquerda(no.getEsquerda()));
            }
            return rotacionarDireita(no);
        }

        if (fator < -1) {
            if (fatorBalanceamento(no.getDireita()) > 0) {
                no.setDireita(rotacionarDireita(no.getDireita()));
            }
            return rotacionarEsquerda(no);
        }

        return no;
    }

    private No rotacionarEsquerda(No no) {
        No novaRaiz = no.getDireita();
        no.setDireita(novaRaiz.getEsquerda());
        novaRaiz.setEsquerda(no);

        atualizarAltura(no);
        atualizarAltura(novaRaiz);
        return novaRaiz;
    }

    private No rotacionarDireita(No no) {
        No novaRaiz = no.getEsquerda();
        no.setEsquerda(novaRaiz.getDireita());
        novaRaiz.setDireita(no);

        atualizarAltura(no);
        atualizarAltura(novaRaiz);
        return novaRaiz;
    }

    private int altura(No no) {
        return no == null ? 0 : no.getAltura();
    }

    private void atualizarAltura(No no) {
        no.setAltura(1 + Math.max(altura(no.getEsquerda()), altura(no.getDireita())));
    }

    private int fatorBalanceamento(No no) {
        return altura(no.getEsquerda()) - altura(no.getDireita());
    }

    public List<Solicitacao> inOrder() {
        List<Solicitacao> solicitacoes = new ArrayList<>();
        inOrder(raiz, solicitacoes);
        return solicitacoes;
    }

    private void inOrder(No no, List<Solicitacao> solicitacoes) {
        if (no == null) {
            return;
        }

        inOrder(no.getEsquerda(), solicitacoes);
        solicitacoes.add(no.getSolicitacao());
        inOrder(no.getDireita(), solicitacoes);
    }

    public Optional<Solicitacao> buscar(Long id) {
        No atual = raiz;

        while (atual != null) {
            if (id.equals(atual.getId())) {
                return Optional.of(atual.getSolicitacao());
            }

            if (id < atual.getId()) {
                atual = atual.getEsquerda();
            } else {
                atual = atual.getDireita();
            }
        }

        return Optional.empty();
    }
}
