package com.example.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class Controlador {

    public static HashMap<String, ArrayList<Contenido>> series = new HashMap<>();
    private static int contadorId = 1;
    private static int contadorVisitas = 0;
    private static String ultimoVisitante = "Ninguno";

    public static Contenido buscarPorId(int id, HttpSession sesion) throws ContenidoNoEncontradoException {
        ArrayList<Contenido> lista = series.get(sesion.getAttribute("usuario"));
        if (lista != null) {
            for (Contenido contenido : lista) {
                if (contenido.getId() == id) {
                    return contenido;
                }
            }
        }
        throw new ContenidoNoEncontradoException("No se encontró el contenido con id " + id + ".");
    }

    @GetMapping("/")
    public String inicio(@CookieValue(name = "usuario", defaultValue = "Anonimo") String ultimoUsuario,
                         Model model, HttpSession sesion) {

        if (ultimoUsuario.equals("Anonimo")) {
            model.addAttribute("error", sesion.getAttribute("error"));
            sesion.removeAttribute("error");
            return "login";
        }
        model.addAttribute("usuario", ultimoUsuario);
        sesion.setAttribute("usuario", ultimoUsuario);
        return "redirect:/series";
    }

    @PostMapping("/inicio")
    public String iniciarSesion(@RequestParam("usuario") String usuario,
                                HttpServletResponse response, HttpSession sesion) {
        try {
            if (usuario == null || usuario.trim().isEmpty()) {
                throw new DatosInvalidosException("El nombre de usuario no puede estar vacío.");
            }
            String usuarioLimpio = usuario.trim();

            Cookie cookie = new Cookie("usuario", usuarioLimpio);
            cookie.setMaxAge(3600);
            cookie.setPath("/");
            response.addCookie(cookie);

            sesion.setAttribute("usuario", usuarioLimpio);
            ultimoVisitante = usuarioLimpio;

            if (!series.containsKey(usuarioLimpio)) {
                series.put(usuarioLimpio, new ArrayList<>());
            }

            return "redirect:/series";
        } catch (DatosInvalidosException | IllegalArgumentException e) {
            sesion.setAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/series")
    public String listarSeries(@CookieValue(name = "usuario", defaultValue = "Anonimo") String usuarioCookie,
                               HttpSession sesion, Model model) {
        String usuario = (String) sesion.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        if (!series.containsKey(usuario)) {
            series.put(usuario, new ArrayList<>());
        }

        contadorVisitas++;

        model.addAttribute("visitas", contadorVisitas);
        model.addAttribute("ultimoVisitante", ultimoVisitante);
        model.addAttribute("usuarioCookie", usuarioCookie);
        model.addAttribute("usuarioSesion", usuario);
        model.addAttribute("series", series.get(usuario));
        model.addAttribute("error", sesion.getAttribute("error"));
        sesion.removeAttribute("error");

        return "series";
    }

    @GetMapping("/anadirSerie")
    public String anadirSerie(@RequestParam("titulo") String titulo,
                              @RequestParam("numeroTemporadas") int numeroTemporadas,
                              @RequestParam("genero") String genero,
                              @RequestParam("creador") String creador,
                              HttpSession sesion) {
        String usuario = (String) sesion.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        if (!series.containsKey(usuario)) {
            series.put(usuario, new ArrayList<>());
        }
        ArrayList<Contenido> listaUsuario = series.get(usuario);

        try {
            int id = contadorId;
            Serie serie = new Serie(id, titulo, numeroTemporadas, genero, creador, false);
            contadorId++;
            listaUsuario.add(serie);
        } catch (DatosInvalidosException e) {
            sesion.setAttribute("error", e.getMessage());
        }

        return "redirect:/series";
    }

    @GetMapping("/anadirPelicula")
    public String anadirPelicula(@RequestParam("titulo") String titulo,
                                 @RequestParam("duracion") int duracion,
                                 @RequestParam("genero") String genero,
                                 @RequestParam("creador") String creador,
                                 HttpSession sesion) {
        String usuario = (String) sesion.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        if (!series.containsKey(usuario)) {
            series.put(usuario, new ArrayList<>());
        }
        ArrayList<Contenido> listaUsuario = series.get(usuario);

        try {
            int id = contadorId;
            Pelicula pelicula = new Pelicula(id, titulo, duracion, genero, creador, false);
            contadorId++;
            listaUsuario.add(pelicula);
        } catch (DatosInvalidosException e) {
            sesion.setAttribute("error", e.getMessage());
        }

        return "redirect:/series";
    }

    @GetMapping("/delete")
    public String eliminarSerie(@RequestParam("id") int id, HttpSession sesion) {
        String usuario = (String) sesion.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            series.get(usuario).remove(buscarPorId(id, sesion));
        } catch (ContenidoNoEncontradoException e) {
            sesion.setAttribute("error", e.getMessage());
        }
        return "redirect:/series";
    }

    @GetMapping("/alterarVisto")
    public String alterarVisto(@RequestParam("id") int id, HttpSession sesion) {
        String usuario = (String) sesion.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        try {
            buscarPorId(id, sesion).alterarVisto();
        } catch (ContenidoNoEncontradoException e) {
            sesion.setAttribute("error", e.getMessage());
        }
        return "redirect:/series";
    }

    @GetMapping("/ordenar")
public String ordenarSeries(@RequestParam("orden") String orden, HttpSession sesion) {
    String usuario = (String) sesion.getAttribute("usuario");
    if (usuario == null) {
        return "redirect:/";
    }

    ArrayList<Contenido> lista = series.get(usuario);
    try {
        if (lista == null || lista.isEmpty()) {
            throw new ContenidoNoEncontradoException("No hay contenido para ordenar.");
        }
        if ("asc".equals(orden)) {
            Collections.sort(lista);
        } else if ("desc".equals(orden)) {
            Collections.sort(lista, Collections.reverseOrder());
        } else {
            throw new DatosInvalidosException("Criterio de ordenación no válido.");
        }
    } catch (ContenidoNoEncontradoException | DatosInvalidosException e) {
        sesion.setAttribute("error", e.getMessage());
    }

    return "redirect:/series";
}

@GetMapping("/cerrarSesion")
public String cerrarSesion(HttpSession sesion, HttpServletResponse response) {
    
    sesion.removeAttribute("usuario");
    sesion.removeAttribute("error");
    Cookie cookie = new Cookie("usuario", null);
    cookie.setMaxAge(0);
    cookie.setPath("/");
    response.addCookie(cookie);

    return "redirect:/";
}
}