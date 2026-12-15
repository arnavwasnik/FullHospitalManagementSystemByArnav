FROM eclipse-temurin:8-jdk

WORKDIR /app

COPY src ./src

RUN mkdir out && javac -d out src/hospital/*.java

EXPOSE 8080

CMD ["java", "-cp", "out", "hospital.HospitalApiServer"]