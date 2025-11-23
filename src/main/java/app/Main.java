package app;

import crud.*;
import model.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final AutorCRUD autorCRUD = new AutorCRUD();
    private static final LibroCRUD libroCRUD = new LibroCRUD();
    private static final SocioCRUD socioCRUD = new SocioCRUD();
    private static final PrestamoCRUD prestamoCRUD = new PrestamoCRUD();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- BibliotecaCLI ---");
            System.out.println("1. Gestión de Libros");
            System.out.println("2. Gestión de Socios");
            System.out.println("3. Préstamos y Devoluciones");
            System.out.println("0. Salir");
            System.out.print("Elige opción: ");
            int op = Integer.parseInt(sc.nextLine());
            switch (op) {
                case 1: menuLibros(); break;
                case 2: menuSocios(); break;
                case 3: menuPrestamos(); break;
                case 0: System.out.println("Hasta luego, cielo."); return;
                default: System.out.println("Opción inválida."); break;
            }
        }
    }

    private static void menuLibros() {
        while (true) {
            System.out.println("\n-- Libros --");
            System.out.println("1. Añadir libro");
            System.out.println("2. Buscar por ISBN");
            System.out.println("3. Buscar por título");
            System.out.println("4. Listar todos");
            System.out.println("5. Modificar libro");
            System.out.println("6. Eliminar libro");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            int op = Integer.parseInt(sc.nextLine());
            try {
                switch (op) {
                    case 1:
                        System.out.print("ISBN: "); String isbn = sc.nextLine();
                        System.out.print("Título: "); String titulo = sc.nextLine();
                        System.out.print("Autor ID (o ENTER): "); String aIdStr = sc.nextLine();
                        Integer autorId = (aIdStr.isEmpty()) ? null : Integer.parseInt(aIdStr);
                        System.out.print("Año publicación (o ENTER): "); String yStr = sc.nextLine();
                        Integer ano = (yStr.isEmpty()) ? null : Integer.parseInt(yStr);
                        System.out.print("Cantidad total: "); int ct = Integer.parseInt(sc.nextLine());
                        Libro libro = new Libro();
                        libro.setIsbn(isbn); libro.setTitulo(titulo); libro.setAutorId(autorId);
                        libro.setAnoPublicacion(ano); libro.setCantidadTotal(ct); libro.setCantidadDisponible(ct);
                        if (libroCRUD.agregarLibro(libro)) System.out.println("Libro agregado.");
                        else System.out.println("No se pudo agregar libro.");
                        break;
                    case 2:
                        System.out.print("ISBN: "); String buscarIsbn = sc.nextLine();
                        Libro l = libroCRUD.buscarPorIsbn(buscarIsbn);
                        if (l != null) System.out.println("Título: " + l.getTitulo() + " | Disponibles: " + l.getCantidadDisponible());
                        else System.out.println("No encontrado.");
                        break;
                    case 3:
                        System.out.print("Título (parcial): "); String part = sc.nextLine();
                        List<Libro> encontrados = libroCRUD.buscarPorTitulo(part);
                        for (Libro li : encontrados) System.out.println(li.getIsbn() + " - " + li.getTitulo() + " (disp:" + li.getCantidadDisponible() + ")");
                        break;
                    case 4:
                        List<Libro> todos = libroCRUD.listarTodos();
                        for (Libro t : todos) System.out.println(t.getIsbn() + " - " + t.getTitulo() + " | disp: " + t.getCantidadDisponible());
                        break;
                    case 5:
                        System.out.print("ISBN a modificar: "); String isbnMod = sc.nextLine();
                        Libro mod = libroCRUD.buscarPorIsbn(isbnMod);
                        if (mod == null) { System.out.println("No existe."); break; }
                        System.out.print("Nuevo título ("+mod.getTitulo()+"): "); String nt = sc.nextLine();
                        if (!nt.isEmpty()) mod.setTitulo(nt);
                        System.out.print("Nuevo autor ID (ENTER para mantener): "); String na = sc.nextLine();
                        if (!na.isEmpty()) mod.setAutorId(Integer.parseInt(na));
                        System.out.print("Nuevo año (ENTER para mantener): "); String ny = sc.nextLine();
                        if (!ny.isEmpty()) mod.setAnoPublicacion(Integer.parseInt(ny));
                        System.out.print("Nueva cantidad total ("+mod.getCantidadTotal()+"): "); String nct = sc.nextLine();
                        if (!nct.isEmpty()) {
                            int nuevaTotal = Integer.parseInt(nct);
                            int diff = nuevaTotal - mod.getCantidadTotal();
                            mod.setCantidadTotal(nuevaTotal);
                            mod.setCantidadDisponible(mod.getCantidadDisponible() + diff);
                        }
                        if (libroCRUD.actualizar(mod)) System.out.println("Actualizado.");
                        else System.out.println("No se pudo actualizar.");
                        break;
                    case 6:
                        System.out.print("ISBN a eliminar: "); String isbnDel = sc.nextLine();
                        if (libroCRUD.eliminarSiSinPrestamos(isbnDel)) System.out.println("Eliminado.");
                        else System.out.println("No se pudo eliminar (quizá tiene préstamos activos).");
                        break;
                    case 0: return;
                    default: System.out.println("Opción inválida."); break;
                }
            } catch (SQLException ex) {
                System.out.println("Error BD: " + ex.getMessage());
            }
        }
    }

    private static void menuSocios() {
        while (true) {
            System.out.println("\n-- Socios --");
            System.out.println("1. Registrar socio");
            System.out.println("2. Buscar por DNI");
            System.out.println("3. Listar todos");
            System.out.println("4. Modificar socio");
            System.out.println("5. Dar de baja");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            int op = Integer.parseInt(sc.nextLine());
            try {
                switch (op) {
                    case 1:
                        Socio s = new Socio();
                        System.out.print("Nombre: "); s.setNombre(sc.nextLine());
                        System.out.print("Apellido: "); s.setApellido(sc.nextLine());
                        System.out.print("DNI: "); s.setDni(sc.nextLine());
                        System.out.print("Teléfono: "); s.setTelefono(sc.nextLine());
                        if (socioCRUD.crearSocio(s)) System.out.println("Socio creado. ID: " + s.getId());
                        else System.out.println("No se creó socio.");
                        break;
                    case 2:
                        System.out.print("DNI: "); String dni = sc.nextLine();
                        Socio found = socioCRUD.buscarPorDni(dni);
                        if (found != null) System.out.println(found.getId() + " - " + found.getNombre() + " " + found.getApellido());
                        else System.out.println("No encontrado.");
                        break;
                    case 3:
                        List<Socio> ss = socioCRUD.listarTodos();
                        for (Socio so: ss) System.out.println(so.getId() + " - " + so.getNombre() + " " + so.getApellido() + " | DNI: " + so.getDni());
                        break;
                    case 4:
                        System.out.print("DNI del socio a modificar: "); String dniM = sc.nextLine();
                        Socio mod = socioCRUD.buscarPorDni(dniM);
                        if (mod == null) { System.out.println("No existe."); break; }
                        System.out.print("Nuevo nombre ("+mod.getNombre()+"): "); String nn = sc.nextLine(); if (!nn.isEmpty()) mod.setNombre(nn);
                        System.out.print("Nuevo apellido ("+mod.getApellido()+"): "); String na = sc.nextLine(); if (!na.isEmpty()) mod.setApellido(na);
                        System.out.print("Nuevo teléfono ("+mod.getTelefono()+"): "); String nt = sc.nextLine(); if (!nt.isEmpty()) mod.setTelefono(nt);
                        if (socioCRUD.actualizar(mod)) System.out.println("Actualizado.");
                        else System.out.println("No se pudo actualizar.");
                        break;
                    case 5:
                        System.out.print("ID del socio a dar de baja: "); int idDel = Integer.parseInt(sc.nextLine());
                        if (socioCRUD.darBajaSiSinPendientes(idDel)) System.out.println("Baja realizada.");
                        else System.out.println("No se puede dar de baja (tiene préstamos pendientes).");
                        break;
                    case 0: return;
                    default: System.out.println("Opción inválida."); break;
                }
            } catch (SQLException ex) {
                System.out.println("Error BD: " + ex.getMessage());
            }
        }
    }

    private static void menuPrestamos() {
        while (true) {
            System.out.println("\n-- Préstamos --");
            System.out.println("1. Realizar préstamo");
            System.out.println("2. Devolver libro");
            System.out.println("3. Listar préstamos activos");
            System.out.println("4. Listar préstamos de un socio");
            System.out.println("5. Ver libros prestados y quién los tiene");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            int op = Integer.parseInt(sc.nextLine());
            try {
                switch (op) {
                    case 1:
                        System.out.print("ISBN: "); String isbn = sc.nextLine();
                        System.out.print("ID socio: "); int socioId = Integer.parseInt(sc.nextLine());
                        System.out.print("Dias de préstamo: "); int dias = Integer.parseInt(sc.nextLine());
                        Prestamo p = new Prestamo();
                        p.setLibroIsbn(isbn);
                        p.setSocioId(socioId);
                        p.setFechaPrestamo(Date.valueOf(LocalDate.now()));
                        p.setFechaDevolucionPrevista(Date.valueOf(LocalDate.now().plusDays(dias)));
                        if (prestamoCRUD.prestarLibro(p)) System.out.println("Préstamo realizado. ID: " + p.getId());
                        else System.out.println("No se pudo realizar préstamo (quizá no hay disponibles).");
                        break;
                    case 2:
                        System.out.print("ID del préstamo a devolver: "); int prestId = Integer.parseInt(sc.nextLine());
                        if (prestamoCRUD.devolverLibro(prestId, Date.valueOf(LocalDate.now()))) System.out.println("Devuelto.");
                        else System.out.println("No se pudo devolver (verifica ID o ya fue devuelto).");
                        break;
                    case 3:
                        List<Prestamo> activos = prestamoCRUD.listarActivos();
                        for (Prestamo pr: activos) System.out.println(pr.getId() + " - " + pr.getLibroIsbn() + " | Socio: " + pr.getSocioId() + " | Hasta: " + pr.getFechaDevolucionPrevista());
                        break;
                    case 4:
                        System.out.print("ID socio: "); int sId = Integer.parseInt(sc.nextLine());
                        List<Prestamo> list = prestamoCRUD.listarPorSocio(sId);
                        for (Prestamo pr: list) System.out.println(pr.getId() + " - " + pr.getLibroIsbn() + " | Estado: " + pr.getEstado());
                        break;
                    case 5:
                        List<String> info = prestamoCRUD.librosPrestadosConSocio();
                        for (String line : info) System.out.println(line);
                        break;
                    case 0: return;
                    default: System.out.println("Opción inválida."); break;
                }
            } catch (SQLException ex) {
                System.out.println("Error BD: " + ex.getMessage());
            }
        }
    }
}
