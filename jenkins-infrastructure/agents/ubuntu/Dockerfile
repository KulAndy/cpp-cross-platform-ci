FROM ubuntu:26.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && apt-get install -y --no-install-recommends \
    openssh-server \
    openjdk-21-jre-headless \
    git \
    ca-certificates \
    cmake \
    ninja-build \
    build-essential \
    cppcheck \
    clang-format \
    clang-tidy \
    && rm -rf /var/lib/apt/lists/*

RUN useradd \
    --create-home \
    --shell /bin/bash \
    jenkins \
    && mkdir -p /home/jenkins/agent \
    && chown -R jenkins:jenkins /home/jenkins

COPY entrypoint.sh /usr/local/bin/agent-entrypoint

RUN chmod +x /usr/local/bin/agent-entrypoint

EXPOSE 22

ENTRYPOINT ["/usr/local/bin/agent-entrypoint"]
