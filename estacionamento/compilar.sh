#!/bin/bash
# Script para compilar e executar o Sistema de Estacionamento
# Execute: chmod +x compilar.sh && ./compilar.sh

echo "=== Compilando Sistema de Estacionamento ==="
mkdir -p out

javac -d out \
  model/Veiculo.java \
  model/Carro.java \
  model/Moto.java \
  model/Caminhao.java \
  model/Proprietario.java \
  model/Vaga.java \
  model/Ticket.java \
  repository/Repositorio.java \
  repository/ProprietarioRepository.java \
  repository/VeiculoRepository.java \
  repository/VagaRepository.java \
  repository/TicketRepository.java \
  service/AuthService.java \
  service/EstacionamentoService.java \
  ui/Menu.java \
  Main.java

if [ $? -eq 0 ]; then
  echo "=== Compilado com sucesso! Iniciando... ==="
  cd out && java Main
else
  echo "=== ERRO na compilacao ==="
fi
