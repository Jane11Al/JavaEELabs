FROM ubuntu:latest
LABEL authors="Game Machine"

ENTRYPOINT ["top", "-b"]