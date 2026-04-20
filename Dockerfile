# IBM App. Connect Enterprise v12 (12.0.12.24-r1)

ARG FROMIMAGE=harbor.unicreditgroup.zaba.hr/ace/ace:12.0.12.24-r1

FROM ${FROMIMAGE}

MAINTAINER Ivan Jukic <ivan.jukic@ibm.com>

USER root

RUN mkdir -p /home/aceuser/app

COPY . /home/aceuser/app

RUN export LICENSE=accept \
    && mkdir -p /home/aceuser/tls \
    && cp /home/aceuser/app/DirectChannelsUCB/initial-config/serverconf/server.conf.yaml /home/aceuser/ace-server/overrides \
    && cp /home/aceuser/app/DirectChannelsUCB/initial-config/truststore/* /home/aceuser/tls \
    && . /opt/ibm/ace-12/server/bin/mqsiprofile \
	&& ibmint package --compile-maps-and-schemas --input-path /home/aceuser/app --output-bar-file /home/aceuser/initial-config/generated-bar/DirectChannelsUCB.bar \ 
	&& ibmint deploy --input-bar-file /home/aceuser/initial-config/generated-bar/DirectChannelsUCB.bar --output-work-directory /home/aceuser/ace-server/ 2>&1 > /home/aceuser/initial-config/generated-bar/deploys \ 
	&& ibmint optimize server --work-dir /home/aceuser/ace-server \
	&& mqsisetdbparms -w /home/aceuser/ace-server/ -n truststore:password -u ignore -p changeit \
	&& mqsiwebuseradmin -w /home/aceuser/ace-server/ -u webadmin -a Pass4Ac3W3bAdmin -c \
    && chmod -R ugo+rwx /home/aceuser/ \
	&& chmod -R ugo+rwx /var/mqsi/

USER 1001





