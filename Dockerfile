FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.24-2
USER root

# libgomp: libjllama.so (de.kherud:llama) la necesita para cargar el modelo local
RUN microdnf install -y tzdata libgomp \
    && ln -fs /usr/share/zoneinfo/Europe/Madrid /etc/localtime \
    && echo "Europe/Madrid" > /etc/timezone \
    && microdnf clean all

RUN mkdir -p /app/assets/multimedia
RUN mkdir -p /app/assets/multimedia/avatars
RUN mkdir -p /app/assets/multimedia/cv

# Directorios del volumen compartido (el PVC los sobreescribirá en runtime)
RUN mkdir -p /app/shared-data/uploads/peticiones-tareas
RUN mkdir -p /app/shared-data/volumenDocumentos

# Permisos para UID arbitrario de OpenShift (SCC restricted)
RUN chown -R 1001:0 /app && chmod -R g=u /app

WORKDIR /app

COPY target/janus-backend-*.jar app.jar
COPY docker-run.sh /entrypoint.sh

RUN chmod +x /entrypoint.sh
CMD ["/entrypoint.sh"]