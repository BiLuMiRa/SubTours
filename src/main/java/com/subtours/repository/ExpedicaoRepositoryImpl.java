package com.subtours.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.model.Expedicao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class ExpedicaoRepositoryImpl implements ExpedicaoRepositoryCustom {
    @PersistenceContext
    private EntityManager em;

    @Override 
    public List<Expedicao> buscarComFiltros(
        situacaoExpedicaoEnum situacao,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        Integer idCaverna,
        BigDecimal orcamentoMinimo
    ) {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Expedicao> cq = cb.createQuery(Expedicao.class);
        Root<Expedicao> expedicao = cq.from(Expedicao.class);

        cq.distinct(true);

        List<Predicate> predicates = new ArrayList<>();

        if (situacao != null) {
            predicates.add(cb.equal(expedicao.get("situacao"), situacao));
        }
        if (dataInicio != null) {
            predicates.add(cb.greaterThanOrEqualTo(expedicao.get("inicio"), dataInicio));
        }
        if (dataFim != null) {
            predicates.add(cb.lessThanOrEqualTo(expedicao.get("termino"), dataFim));
        }
        if (idCaverna != null) {
            predicates.add(cb.equal(expedicao.get("caverna").get("idCaverna"), idCaverna));
        }
        if (orcamentoMinimo != null) {
            predicates.add(cb.greaterThanOrEqualTo(expedicao.get("orcamento"), orcamentoMinimo));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(expedicao.get("inicio")));

        return em.createQuery(cq).getResultList();
    }
}
