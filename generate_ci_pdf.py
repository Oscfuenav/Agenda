import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, HRFlowable
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle

pdf_paths = [
    r'C:\Users\User\Desktop\Guia_Integracion_Continua_Git_Docker_YAML.pdf',
    r'C:\Users\User\AndroidStudioProjects\Agenda20\Guia_Integracion_Continua_Git_Docker_YAML.pdf'
]

for pdf_path in pdf_paths:
    doc = SimpleDocTemplate(
        pdf_path,
        pagesize=letter,
        rightMargin=35, leftMargin=35, topMargin=35, bottomMargin=35
    )

    styles = getSampleStyleSheet()

    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Heading1'],
        fontName='Helvetica-Bold',
        fontSize=18,
        leading=22,
        textColor=colors.HexColor('#0D47A1'),
        alignment=1,
        spaceAfter=6
    )

    subtitle_style = ParagraphStyle(
        'DocSubTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Oblique',
        fontSize=10,
        leading=13,
        textColor=colors.HexColor('#37474F'),
        alignment=1,
        spaceAfter=12
    )

    sec_title_style = ParagraphStyle(
        'SecTitle',
        parent=styles['Heading2'],
        fontName='Helvetica-Bold',
        fontSize=12,
        leading=15,
        textColor=colors.HexColor('#1565C0'),
        spaceBefore=10,
        spaceAfter=5
    )

    comp_name_style = ParagraphStyle(
        'CompName',
        fontName='Helvetica-Bold',
        fontSize=9,
        leading=12,
        textColor=colors.HexColor('#0D47A1')
    )

    comp_desc_style = ParagraphStyle(
        'CompDesc',
        fontName='Helvetica',
        fontSize=8.5,
        leading=11.5,
        textColor=colors.HexColor('#212121')
    )

    story = []

    story.append(Paragraph('Guía de Integración Continua (Git + Docker + YAML)', title_style))
    story.append(Paragraph('Explicación detallada de la tubería CI, la configuración Docker, el flujo YAML y las Pruebas Unitarias', subtitle_style))
    story.append(HRFlowable(width='100%', thickness=1.5, color=colors.HexColor('#0D47A1'), spaceAfter=12))

    secciones = [
        {
            'titulo': '1. Pruebas Unitarias Automatizadas (Crear y Eliminar Contactos)',
            'desc': 'Se han creado tests específicos en src/test/java/com/example/agenda20/ContactoRepositoryTest.kt usando FakeAgendaRepository.kt.',
            'filas': [
                ('crearContacto_insertaCorrectamente()', 'Verifica la creación de un contacto nuevo. Inicializa un objeto Contacto con id="", invoca fakeRepository.guardar() y comprueba con assertTrue(guardadoExitoso) y assertEquals(1, cantidad) que el registro se ha insertado correctamente en el repositorio.'),
                ('eliminarContacto_borraCorrectamente()', 'Verifica el borrado de un contacto existente. Inserta primero un contacto con id="c-100", llama a fakeRepository.eliminar("c-100") y comprueba con assertNull() que el contacto ya no existe en el repositorio.')
            ]
        },
        {
            'titulo': '2. Flujo de Integración Continua YAML (.github/workflows/ci.yml)',
            'desc': 'Archivo de configuración YAML para GitHub Actions que automatiza la compilación y ejecución de tests en la nube cada vez que se sube código a Git.',
            'filas': [
                ('on: push / pull_request', 'Disparadores automáticos: el flujo se ejecuta automáticamente al hacer git push o abrir un pull request en la rama main o master.'),
                ('runs-on: ubuntu-latest', 'Ejecuta el trabajo de CI sobre una máquina virtual limpia con Ubuntu Linux en los servidores de GitHub.'),
                ('actions/checkout@v4', 'Paso 1: Descarga el código fuente actualizado del repositorio Git.'),
                ('actions/setup-java@v4 (Temurin 17)', 'Paso 2: Configura el entorno Java 17 (JDK) necesario para compilar Android.'),
                ('run: ./gradlew testDebugUnitTest', 'Paso 3: Ejecuta automáticamente todos los tests unitarios (incluyendo los de crear y eliminar). Si falla algún test, la integración continua detiene el proceso e informa del error.'),
                ('run: ./gradlew assembleDebug', 'Paso 4: Compila el APK de depuración (app-debug.apk).'),
                ('actions/upload-artifact@v4', 'Paso 5: Sube y guarda el archivo APK generado como un artefacto descargable en GitHub.')
            ]
        },
        {
            'titulo': '3. Contenedor Docker para Entorno Aislado (Dockerfile)',
            'desc': 'Archivo de construcción de una imagen Docker personalizada con Java 17 y Android SDK Command Line Tools.',
            'filas': [
                ('FROM eclipse-temurin:17-jdk', 'Imagen base oficial de Linux con JDK 17.'),
                ('ENV ANDROID_SDK_ROOT', 'Define la variable de entorno para la instalación del SDK de Android.'),
                ('RUN wget ... cmdline-tools', 'Descarga e instala automáticamente la versión oficial de las Command Line Tools de Android.'),
                ('RUN yes | sdkmanager --licenses', 'Acepta automáticamente las licencias del SDK de Android e instala android-35 y build-tools;35.0.0.'),
                ('COPY . . & RUN chmod +x ./gradlew', 'Copia el código fuente al contenedor y asigna permisos de ejecución al script Gradle.'),
                ('CMD ["./gradlew", "testDebugUnitTest", "assembleDebug"]', 'Comando por defecto que ejecuta los tests y compila el APK al lanzar el contenedor.')
            ]
        },
        {
            'titulo': '4. Guía de Comandos Git para la Entrega',
            'desc': 'Comandos paso a paso para subir el proyecto a GitHub/GitLab y obtener el enlace de entrega exigido.',
            'filas': [
                ('git init', 'Inicializa el repositorio Git en la carpeta de tu proyecto (si no estaba inicializado).'),
                ('git add .', 'Añade todos los archivos creados (código, Dockerfile, ci.yml y tests) al área de preparación.'),
                ('git commit -m "feat: CI con Docker, YAML y tests de crear/eliminar"', 'Crea el commit guardando los cambios localmente.'),
                ('git remote add origin <URL_DE_TU_REPOSITTORIO>', 'Vincula tu proyecto local con tu repositorio remoto de GitHub o GitLab.'),
                ('git push -u origin main', 'Sube los cambios a la nube. Al hacerlo, GitHub Actions ejecutará automáticamente el flujo YAML de CI.')
            ]
        }
    ]

    for sec in secciones:
        story.append(Paragraph(sec['titulo'], sec_title_style))
        desc_res = sec['desc']
        story.append(Paragraph(f'<b>Resumen:</b> {desc_res}', comp_desc_style))
        story.append(Spacer(1, 3))

        table_data = [[Paragraph('Componente / Comando', comp_name_style), Paragraph('Explicación Detallada', comp_desc_style)]]
        for f_name, f_desc in sec['filas']:
            table_data.append([
                Paragraph(f'<code>{f_name}</code>', comp_name_style),
                Paragraph(f_desc, comp_desc_style)
            ])

        t = Table(table_data, colWidths=[145, 387])
        t.setStyle(TableStyle([
            ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#E3F2FD')),
            ('TEXTCOLOR', (0,0), (-1,0), colors.HexColor('#0D47A1')),
            ('ALIGN', (0,0), (-1,-1), 'LEFT'),
            ('VALIGN', (0,0), (-1,-1), 'TOP'),
            ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor('#BBDEFB')),
            ('TOPPADDING', (0,0), (-1,-1), 3.5),
            ('BOTTOMPADDING', (0,0), (-1,-1), 3.5),
        ]))
        story.append(t)
        story.append(Spacer(1, 10))

    doc.build(story)
    print('PDF de CI generado con éxito en:', pdf_path)
