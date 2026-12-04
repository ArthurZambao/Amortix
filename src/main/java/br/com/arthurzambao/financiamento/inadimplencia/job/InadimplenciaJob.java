package br.com.arthurzambao.financiamento.inadimplencia.job;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.com.arthurzambao.financiamento.inadimplencia.service.InadimplenciaService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Component
public class InadimplenciaJob {

	private final InadimplenciaService inadimplenciaService;

	public InadimplenciaJob(InadimplenciaService inadimplenciaService) {
		this.inadimplenciaService = inadimplenciaService;
	}

	@Scheduled(cron = "${financiamento.inadimplencia.cron:0 0 1 * * *}")
	@SchedulerLock(name = "InadimplenciaJob", lockAtLeastFor = "PT5M", lockAtMostFor = "PT30M")
	public void executar() {
		inadimplenciaService.processar(LocalDate.now());
	}
}
