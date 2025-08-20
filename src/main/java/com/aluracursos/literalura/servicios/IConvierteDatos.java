package com.aluracursos.literalura.servicios;

public interface IConvierteDatos {
    <T> T obtenerDatos(String json, Class<T> clase); // <T>: para aceptar cualquier tipo de dato y T para indicar que permite cualquier retorno
}
