#FROM openjdk:11-jre-slim
FROM openjdk:17-ea-jdk-slim
LABEL author="transfer-mbapi port: 3005 update 01-04-2026"
RUN mkdir /app
RUN mkdir -p /app/keys

COPY ./target/*.jar /app/run.jar
#COPY ./jdbprivate.key /app/jdbprivate.key
#COPY ./lmps-core.key /app/lmps-core.key
EXPOSE 3005
ENV TZ=Asia/Bangkok
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
CMD ["java", "-jar", "-Duser.timezone=GMT+7", "/app/run.jar"]


# ## Note
## run build project to docker image
# # docker build . -t transfer-mbapi:v1.36

# # docker build . -t transfer-mbapi:v1.21

## list docker image
# # docker images

## login to jdb registry private
# # docker login https://jdb-docker-registry:5000 /// ## jdbdocker / Jdb@docker

## add tag images befor push
# # docker tag transfer-mbapi:v1.36 jdb-docker-registry:5000/mbapi-uat/transfer-mbapi:v1.36

# # docker tag transfer-mbapi:v1.21 jdb-docker-registry:5000/mbapi-pro/transfer-mbapi:v1.21


## push to jdb registry private
# # docker push jdb-docker-registry:5000/mbapi-uat/transfer-mbapi:v1.36

# # docker push jdb-docker-registry:5000/mbapi-pro/transfer-mbapi:v1.21

## run for test
# # docker run --publish 3005:3005 --name transfer-mbapi transfer-mbapi:v1.1