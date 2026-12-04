FROM alpine:3.21

RUN apk add --no-cache \
    openssh \
    openjdk21-jre \
    git \
    ca-certificates \
    cmake \
    ninja \
    build-base \
    cppcheck

RUN adduser -D \
    -h /home/jenkins \
    -s /bin/sh \
    jenkins \
    && passwd -d jenkins \
    && mkdir -p /home/jenkins/agent \
    && chown -R jenkins:jenkins /home/jenkins

COPY entrypoint.sh /usr/local/bin/agent-entrypoint

RUN chmod +x /usr/local/bin/agent-entrypoint

EXPOSE 22

ENTRYPOINT ["/usr/local/bin/agent-entrypoint"]
