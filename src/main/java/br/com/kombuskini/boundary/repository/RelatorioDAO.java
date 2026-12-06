package br.com.kombuskini.boundary.repository;

import br.com.kombuskini.entity.LinhaRelatorioVendas;

import java.time.LocalDate;
import java.util.List;

public interface RelatorioDAO {
    List<LinhaRelatorioVendas> relatorioVendas(LocalDate inicio, LocalDate fim);
}
