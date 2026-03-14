package br.com.gestaobarbearia.controller;

import br.com.gestaobarbearia.dao.AgendamentoDAO;
import br.com.gestaobarbearia.dao.BloqueioHorarioDAO;
import br.com.gestaobarbearia.dao.HorarioDAO;
import br.com.gestaobarbearia.dao.ServicoDAO;
import br.com.gestaobarbearia.model.Agendamento;
import br.com.gestaobarbearia.model.BloqueioHorario;
import br.com.gestaobarbearia.model.Horario;
import br.com.gestaobarbearia.model.Servico;
import br.com.gestaobarbearia.utils.Conexao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/DisponibilidadeController")
public class DisponibilidadeController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private HorarioDAO horarioDAO;
    private BloqueioHorarioDAO bloqueioDAO;
    private AgendamentoDAO agendamentoDAO;
    private ServicoDAO servicoDAO;

    public void init() throws ServletException {
        try {
            horarioDAO = new HorarioDAO(Conexao.getConnection());
            bloqueioDAO = new BloqueioHorarioDAO(Conexao.getConnection());
            agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
            servicoDAO = new ServicoDAO(Conexao.getConnection());
        } catch (Exception e) {
            throw new ServletException("Erro ao inicializar DAOs", e);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String idBarbeiroStr = request.getParameter("barbeiroId");
            if (idBarbeiroStr == null || idBarbeiroStr.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"message\":\"barbeiroId é obrigatório\"}");
                out.flush();
                return;
            }
            int idBarbeiro = Integer.parseInt(idBarbeiroStr);
            int dias = 7;
            String diasStr = request.getParameter("dias");
            if (diasStr != null && !diasStr.isEmpty()) {
                dias = Integer.parseInt(diasStr);
            }

            int duracaoMinutos = 30;
            String servicoIdsStr = request.getParameter("servicoIds");
            String servicoIdStr = request.getParameter("servicoId");
            List<Integer> servicoIds = new ArrayList<>();
            if (servicoIdsStr != null && !servicoIdsStr.isEmpty()) {
                for (String part : servicoIdsStr.split(",")) {
                    try {
                        servicoIds.add(Integer.parseInt(part.trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            } else if (servicoIdStr != null && !servicoIdStr.isEmpty()) {
                try {
                    servicoIds.add(Integer.parseInt(servicoIdStr.trim()));
                } catch (NumberFormatException ignored) {
                }
            }

            if (!servicoIds.isEmpty()) {
                int soma = 0;
                for (Integer sid : servicoIds) {
                    Servico servico = servicoDAO.buscarServicoPorId(sid);
                    if (servico != null && servico.getDuracaoMinutosServico() > 0) {
                        soma += servico.getDuracaoMinutosServico();
                    }
                }
                if (soma > 0) {
                    duracaoMinutos = soma;
                }
            }

            List<Horario> horarios = horarioDAO.listarHorariosPorBarbeiro(idBarbeiro);
            List<BloqueioHorario> bloqueios = bloqueioDAO.listarBloqueiosPorBarbeiro(idBarbeiro);
            List<Agendamento> agendamentos = agendamentoDAO.listarTodosAgendamentos();
            LocalDate inicio = LocalDate.now();
            LocalDate fim = inicio.plusDays(dias - 1);

            List<BloqueioHorario> bloqueiosPeriodo = bloqueios.stream()
                    .filter(b -> b.getHoraInicioBloqueioHorario() != null
                            && b.getHoraFimBloqueioHorario() != null
                            && (b.getDataBloqueioHorario() == null
                                || (!b.getDataBloqueioHorario().isBefore(inicio)
                                    && !b.getDataBloqueioHorario().isAfter(fim))))
                    .collect(Collectors.toList());

            List<Agendamento> agendamentosPeriodo = agendamentos.stream()
                    .filter(a -> a.getIdBarbeiro() == idBarbeiro
                            && a.getDataAgendamento() != null
                            && !a.getDataAgendamento().isBefore(inicio)
                            && !a.getDataAgendamento().isAfter(fim)
                            && a.getHoraInicioAgendamento() != null
                            && (a.getStatusAgendamento() == null
                                || "Agendado".equalsIgnoreCase(a.getStatusAgendamento())))
                    .collect(Collectors.toList());

            List<Map<String, Object>> diasDisponiveis = new ArrayList<>();
            for (int i = 0; i < dias; i++) {
                LocalDate data = inicio.plusDays(i);
                String diaSemana = diaSemanaPortugues(data.getDayOfWeek());
                List<Horario> horariosDia = horarios.stream()
                        .filter(h -> h.getDiaSemanaHorario() != null
                                && h.getHoraInicioHorario() != null
                                && h.getHoraFimHorario() != null
                                && h.isAtivoHorario()
                                && normalizaDia(diaSemana).equals(normalizaDia(h.getDiaSemanaHorario())))
                        .collect(Collectors.toList());

                List<Map<String, String>> slots = new ArrayList<>();
                for (Horario h : horariosDia) {
                    LocalTime inicioHorario = h.getHoraInicioHorario();
                    LocalTime fimHorario = h.getHoraFimHorario();
                    if (inicioHorario == null || fimHorario == null) {
                        continue;
                    }
                    LocalTime agoraLimite = null;
                    if (data.equals(LocalDate.now())) {
                        agoraLimite = LocalTime.now().withSecond(0).withNano(0);
                    }
                    LocalTime cursor = inicioHorario;
                    while (!cursor.plusMinutes(duracaoMinutos).isAfter(fimHorario)) {
                        LocalTime slotInicio = cursor;
                        LocalTime slotFim = cursor.plusMinutes(duracaoMinutos);

                        boolean bloqueado = bloqueiosPeriodo.stream().anyMatch(b -> {
                            LocalDate dataBloqueio = b.getDataBloqueioHorario();
                            if (dataBloqueio != null && !dataBloqueio.equals(data)) {
                                return false;
                            }
                            return overlaps(slotInicio, slotFim, b.getHoraInicioBloqueioHorario(), b.getHoraFimBloqueioHorario());
                        });
                        boolean ocupado = agendamentosPeriodo.stream().anyMatch(a -> {
                            if (!a.getDataAgendamento().equals(data) || a.getHoraInicioAgendamento() == null) {
                                return false;
                            }
                            LocalTime fimAg = a.getHoraFimAgendamento();
                            if (fimAg == null) {
                                fimAg = a.getHoraInicioAgendamento().plusMinutes(30);
                            }
                            return overlaps(slotInicio, slotFim, a.getHoraInicioAgendamento(), fimAg);
                        });

                        if (agoraLimite != null && slotInicio.isBefore(agoraLimite)) {
                            cursor = cursor.plusMinutes(duracaoMinutos);
                            continue;
                        }
                        if (!bloqueado && !ocupado) {
                            Map<String, String> slot = new HashMap<>();
                            slot.put("horaInicio", slotInicio.toString());
                            slot.put("horaFim", slotFim.toString());
                            slots.add(slot);
                        }
                        cursor = cursor.plusMinutes(duracaoMinutos);
                    }
                }

                Map<String, Object> dia = new HashMap<>();
                dia.put("data", data.toString());
                dia.put("diaSemana", diaSemana);
                dia.put("slots", slots);
                diasDisponiveis.add(dia);
            }

            out.print(toJson(diasDisponiveis));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Erro ao calcular disponibilidade: " + e.getMessage() + "\"}");
        }
        out.flush();
    }

    private boolean overlaps(LocalTime inicioA, LocalTime fimA, LocalTime inicioB, LocalTime fimB) {
        return inicioA.isBefore(fimB) && fimA.isAfter(inicioB);
    }

    private String diaSemanaPortugues(DayOfWeek day) {
        switch (day) {
            case MONDAY:
                return "Segunda";
            case TUESDAY:
                return "Terça";
            case WEDNESDAY:
                return "Quarta";
            case THURSDAY:
                return "Quinta";
            case FRIDAY:
                return "Sexta";
            case SATURDAY:
                return "Sábado";
            case SUNDAY:
                return "Domingo";
            default:
                return "";
        }
    }

    private String normalizaDia(String valor) {
        if (valor == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.trim().toLowerCase();
    }

    private LocalTime roundUpToNextMinutes(LocalTime time, int step) {
        int minute = time.getMinute();
        int mod = minute % step;
        if (mod == 0) {
            return time;
        }
        int add = step - mod;
        return time.plusMinutes(add).withSecond(0).withNano(0);
    }

    private String toJson(List<Map<String, Object>> dias) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < dias.size(); i++) {
            Map<String, Object> dia = dias.get(i);
            @SuppressWarnings("unchecked")
            List<Map<String, String>> slots = (List<Map<String, String>>) dia.get("slots");
            sb.append("{\"data\":\"").append(dia.get("data")).append("\",")
              .append("\"diaSemana\":\"").append(dia.get("diaSemana")).append("\",")
              .append("\"slots\":[");
            for (int j = 0; j < slots.size(); j++) {
                Map<String, String> slot = slots.get(j);
                sb.append("{\"horaInicio\":\"").append(slot.get("horaInicio"))
                  .append("\",\"horaFim\":\"").append(slot.get("horaFim")).append("\"}");
                if (j < slots.size() - 1) {
                    sb.append(",");
                }
            }
            sb.append("]}");
            if (i < dias.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
