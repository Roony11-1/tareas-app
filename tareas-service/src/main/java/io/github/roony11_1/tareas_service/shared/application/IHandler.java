package io.github.roony11_1.tareas_service.shared.application;

@FunctionalInterface
public interface IHandler<INPUT, OUTPUT>
{
    OUTPUT handle(INPUT input);
}
