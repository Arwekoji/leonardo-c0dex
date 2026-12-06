/**
 * TODO: Добавить описание роли элемента.
 */
package org.maven.network;

/*
Алгоритм модуля коннекта сервер <-> клиенты:

  [Шаг 1: Протокол конвертов] ──▶ [Шаг 2: КПП пропусков] ──▶ [Шаг 3: Паспорт клиента]
        (Packet       )              (ConnectionGuard)                (ClientSession)
                                                                       │
  [Шаг 6: Стыковка в ядре] ◀──── [Шаг 5: Шлюз Javalin] ◀──── [Шаг 4: Диспетчер-арбитр]
   (Initializer + Window + UI)      (ServerLauncher)            (SocketHandler)
 */