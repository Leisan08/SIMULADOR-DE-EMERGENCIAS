SIMULADOR DE EMERGENCIAS - PROYECTO NETBEANS
Curso: Analisis de Algoritmos | Lenguaje: Java (Swing)

COMO ABRIRLO
1. Extrae el ZIP completo en una carpeta.
2. Abre Apache NetBeans.
3. File > Open Project (Archivo > Abrir proyecto) y selecciona la carpeta
   SimuladorEmergencias_NetBeans_unSentido (la que contiene nbproject y build.xml).
4. Para ejecutar: clic derecho sobre el proyecto > Run.

COMO EJECUTARLO SIN NETBEANS
   java -jar dist/SimuladorEmergencias.jar

COMO SE USA
- Al iniciar se genera la ciudad (grafo), las calles (naranja con flecha = un solo sentido)
  y las sedes: H = Hospital, B = Bomberos, P = Policia (1 a 2 de cada tipo).
- "Generar emergencia": crea un incidente aleatorio (A = Accidente, I = Incendio, S = Asalto).
  Se pueden generar emergencias sin limite, pero solo 3 activas a la vez;
  si ya hay 3, otro clic no genera incidente hasta que termine una.
  Cada emergencia se atiende en su propio hilo (Thread).
- La unidad sale de la sede de su servicio con menor costo de ruta (Dijkstra),
  atiende el incidente y regresa a la sede compatible mas cercana desde el incidente
  (puede ser otra distinta a la de salida por las calles de un solo sentido).
- Historial: Primera / Anterior / Siguiente / Ultima. Es una lista circular doblemente
  enlazada: Siguiente desde la ultima va a la primera y Anterior desde la primera va a la ultima.

ESTRUCTURAS Y ALGORITMOS
- Grafo dirigido y ponderado con listas enlazadas (Lugar -> lista de Calle).
- Caminos minimos: Dijkstra en Grafo.rutaMinima (pesos no negativos).
- Historial: lista circular doblemente enlazada propia (clase Historial).
- Hilos: un Thread por emergencia; la interfaz se actualiza con SwingUtilities.invokeLater.
  Grafo.rutaMinima y las busquedas de sede son synchronized porque Dijkstra guarda
  datos temporales dentro de cada Lugar.

PARA EDITAR LA INTERFAZ
1. En Projects, expande Source Packages.
2. Abre VentanaPrincipal.java y selecciona la pestana Design.

IMPORTANTE
- VentanaPrincipal.java y VentanaPrincipal.form deben permanecer juntos dentro de src.
- No borres nbproject/project.xml: ese archivo identifica el proyecto para NetBeans.
- El proyecto usa el paquete predeterminado (sin linea package).
