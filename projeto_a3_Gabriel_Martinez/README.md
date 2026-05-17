# Sistema de Eventos da Cidade

Projeto Java em console para cadastro de usuario, cadastro de eventos, confirmacao de participacao, cancelamento e consulta de eventos da cidade.

## Funcionalidades

- Cadastro e atualizacao de usuario
- Cadastro de eventos com:
  - nome
  - endereco
  - cidade
  - categoria
  - horario com `LocalDateTime`
  - descricao
- Consulta de eventos futuros
- Consulta de todos os eventos cadastrados
- Confirmacao de participacao
- Visualizacao de eventos confirmados
- Cancelamento de participacao
- Consulta de eventos ocorrendo agora
- Consulta de eventos ja ocorridos
- Persistencia dos eventos em `events.data`
- Leitura automatica de `events.data` toda vez que o programa inicia

## Estrutura

- `src/main/java/br/com/pratiqueanhembi/model`
- `src/main/java/br/com/pratiqueanhembi/repository`
- `src/main/java/br/com/pratiqueanhembi/service`
- `src/main/java/br/com/pratiqueanhembi/ui`

## Diagrama de Classes

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }

    class ConsoleApplication {
        -Scanner scanner
        -EventService eventService
        +run()
    }

    class EventService {
        -EventRepository eventRepository
        -UserRepository userRepository
        -List~Event~ events
        -UserProfile currentUser
        +registerOrUpdateUser(name, email, phone, city)
        +createEvent(name, address, city, category, dateTime, description)
        +listAllEvents()
        +listUpcomingEvents()
        +listHappeningNow()
        +listPastEvents()
        +listConfirmedEvents()
        +confirmParticipation(eventId)
        +cancelParticipation(eventId)
    }

    class EventRepository {
        +load()
        +saveAll(events)
    }

    class UserRepository {
        +load()
        +save(user)
    }

    class Event {
        -long id
        -String name
        -String address
        -String city
        -EventCategory category
        -LocalDateTime dateTime
        -String description
        +isHappeningNow(now)
        +isPast(now)
        +isUpcoming(now)
    }

    class UserProfile {
        -String name
        -String email
        -String phone
        -String city
        -Set~Long~ confirmedEventIds
    }

    class EventCategory {
        <<enumeration>>
    }

    Main --> ConsoleApplication
    ConsoleApplication --> EventService
    EventService --> EventRepository
    EventService --> UserRepository
    EventService --> Event
    EventService --> UserProfile
    Event --> EventCategory
```

## Como executar

### Com Maven

```bash
mvn compile
mvn exec:java
```

### Com `javac`

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.pratiqueanhembi.Main
```

## Arquivos de persistencia

- `events.data`: armazena todos os eventos cadastrados
- `user.data`: armazena o usuario local e os eventos confirmados

## Observacoes

- O sistema foi construído em paradigma orientado a objetos.
- O projeto segue uma separação simples por camadas, próxima de MVC/Service/Repository.
- A listagem de eventos privilegia a cidade do usuario cadastrado, quando houver.
