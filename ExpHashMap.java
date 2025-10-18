
/**
 * Реализация хэш-таблицы на основе массива с цепочками (separate chaining).
 * Поддерживает динамическое увеличение размера массива при превышении порога загрузки (0.8).
 *
 * @param <K> Тип ключа (не может быть null)
 * @param <V> Тип значения (не может быть null)
 */
public class ExpHashMap <K extends Object, V extends Object> implements HashMap<K, V> {
    
    /**Внутренний массив узлов, используемый для хранения данных.*/
    private Node<K, V>[] array;
    /**Текущее количество элементов в хэш-таблице.*/
    private int size;
    
    @Override
    public int size() {
        return size;
    }
  
    /**Создает пустую хэш-таблицу с начальным размером 10.*/
    @SuppressWarnings("unchecked")
    public ExpHashMap() {
        if (size == 0) {
            array = new Node[10];
        }

        size = 0;
    }

    /**
     * Увеличивает размер внутреннего массива в два раза.
     * Перераспределяет все существующие элементы в новый массив.
     * Используется, когда количество элементов превышает 80% емкости.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        if (size == 0) {
            return;
        }

        Node<K, V>[] newArray = new Node[array.length * 2];

        for (Node<K, V> array1 : array) {
            if (array1 == null) {
                continue;
            }

            while (array1 != null) {
                Node<K, V> current = new Node<>(array1.getKey(), array1.getValue());
                int newIndex = current.getKey().hashCode() % newArray.length;
                
                if (newArray[newIndex] == null) {
                    newArray[newIndex] = current;
                } else {
                    current.setNext(newArray[newIndex]);
                    newArray[newIndex] = current;
                    
                }

                array1 = array1.getNext();
            }
        }

        array = newArray;
    }

    /**
     * Вычисляет хэш-индекс для заданного ключа.
     *
     * @param key Ключ, для которого вычисляется индекс
     * @return Индекс в массиве
     * @throws IllegalArgumentException Если ключ равен null
    */
    private int hash(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        return key.hashCode() % array.length;
    }
    
    /**
     * {@inheritDoc}
    */
    @Override
    public V get(K key){
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        if (array[hash(key)] == null) {
            return null;
        } 

        Node<K, V> current = array[hash(key)];
        while (current != null) {
            if (current.getKey().equals(key)) {
                return current.getValue();
            }

            current = current.getNext();
        }

        return null;
    }
    
    /**
     * {@inheritDoc}
    */
    @Override
    public void put(K key, V val){
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        if (val == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        if (array[hash(key)] == null) {
            array[hash(key)] = new Node<>(key, val);
            size++;

            if (size > array.length * 0.8) {
                resize();
            }

            return;
        } 

        Node<K, V> current = array[hash(key)];
        while (current.getNext() != null) {
            current = current.getNext();
            if (current.getKey().equals(key)) {
                current.setValue(val);
                return;
            }
        }

        current.setNext(new Node<>(key, val));
        size++;

        if (size > array.length * 0.8) {
            resize();
        }
    }
    
    /**
     * {@inheritDoc}
    */
    @Override
    public void remove(K key){
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        if (array[hash(key)] == null) {
            return;
        }

        if (array[hash(key)].getKey().equals(key)) {
            array[hash(key)] = array[hash(key)].getNext();
            size--;
            return;
        }

        Node<K, V> current = array[hash(key)];
        while (current.getNext() != null) {
            if (current.getNext().getKey().equals(key)) {
                current.setNext(current.getNext().getNext());
                size--;
                return;
            }
        }
    }
    
    /**
     * {@inheritDoc}
    */
    @Override
    public String toString(){
        if (size == 0) {
            return "{}";
        }
        
        StringBuilder sb = new StringBuilder("{");
        for (Node<K, V> current : array) {
            while (current != null) {
                String str = current.getKey() + ":" + current.getValue();
                current = current.getNext();
                sb.append(str).append(" ");
            }
        }
        sb.append("}");
        
        return sb.toString();
    }

    /**
     * Внутренний класс, представляющий узел связанного списка.
     * Хранит пару ключ-значение и ссылку на следующий узел.
    */
    private static class Node<K extends Object, V extends Object> {
        /**Ключ (не может быть null).*/
        private K key;
        /**Значение (не может быть null).*/
        private V val;

        /**Ссылка на следующий узел в списке.*/
        private Node<K, V> next;

        /**
         * Создает новый узел с указанным ключом и значением.
         *
         * @param key Ключ (не может быть null)
         * @param val Значение (не может быть null)
         * @throws IllegalArgumentException Если ключ или значение равен null
        */
        public Node(K key, V val) {
            if (key == null) {
                throw new IllegalArgumentException("Key cannot be null");
            }

            if (val == null) {
                throw new IllegalArgumentException("Value cannot be null");
            }

            this.key = key;
            this.val = val;
        }

        /**
         * Возвращает ключ узла.
         *
         * @return Ключ
        */
        public K getKey() {
            return key;
        }

        /**
         * Возвращает значение узла.
         *
         * @return Значение
        */
        public V getValue() {
            return val; 
        }

         /**
         * Устанавливает новое значение узла.
         *
         * @param val Новое значение (не может быть null)
         * @throws IllegalArgumentException Если значение равно null
        */
        public void setValue(V val) {
            if (val == null) {
                throw new IllegalArgumentException("Value cannot be null");
            }
            this.val = val;
        }

        /**
         * Устанавливает ссылку на следующий узел.
         *
         * @param next Следующий узел
        */
        public void setNext(Node<K, V> next) {
            this.next = next;
        }

        /**
         * Возвращает ссылку на следующий узел.
         *
         * @return Следующий узел
        */
        public Node<K, V> getNext() {
            return this.next;
        }
    }
    
    public static void main(String[] args) {
        ExpHashMap<String, String> map = new ExpHashMap<>();
       
        for (int i = 0; i < 100; i++) {
            map.put("key" + i, "value" + i);
        }

        for (int i = 0; i < 100; i++) {
            if (i % 2 == 0) {
                map.remove("key" + i);
            }
        }

        for (int i = 0; i < 100; i++) {
            if (i % 2 != 0) {
                System.out.println(map.get("key" + i));
            }
        }
    }
}
