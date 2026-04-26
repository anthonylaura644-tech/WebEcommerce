import { Badge } from "@/components/ui/badge";
import { Card, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";

const navItems = [
  { label: "inicio", active: false },
  { label: "Gestión de Pedidos", active: true },
  { label: "Catálogo", active: false },
];

const orders = [
  {
    id: "ORD-2026-001",
    date: "13/04/2026",
    client: "Adrian Cliente",
    products: 'Panel HMI 7", PLC S7-300',
    total: "S/ 2147.25",
    status: "Pendiente",
    badge: "🟡 Pendiente",
    badgeClass:
      "bg-[#ca8a0433] text-yellow-600 border-[#e7d2a6] hover:bg-[#ca8a0433]",
  },
  {
    id: "ORD-2026-001",
    date: "13/04/2026",
    client: "Adrian Cliente",
    products: 'Panel HMI 7", PLC S7-300',
    total: "S/ 2147.25",
    status: "En camino",
    badge: "🔵 En camino",
    badgeClass:
      "bg-[#2563eb33] text-blue-600 border-[#2563eb80] hover:bg-[#2563eb33]",
  },
  {
    id: "ORD-2026-001",
    date: "13/04/2026",
    client: "Adrian Cliente",
    products: 'Panel HMI 7", PLC S7-300',
    total: "S/ 2147.25",
    status: "Entregado",
    badge: "🟢 Entregado",
    badgeClass:
      "bg-[#2edc7833] text-green-600 border-[#2edc78] hover:bg-[#2edc7833]",
  },
];

export const TGestionDePedidos = (): JSX.Element => {
  return (
    <main className="min-h-screen w-full bg-[linear-gradient(327deg,rgba(238,242,255,1)_0%,rgba(237,233,254,1)_100%)]">
      <header className="border border-violet-100 bg-white">
        <div className="mx-auto flex min-h-[96px] max-w-[1728px] items-center justify-between gap-6 px-8 py-4">
          <div className="flex items-center gap-4">
            <img
              className="h-[42px] w-auto object-contain"
              alt="Image"
              src="/figmaAssets/image-6.png"
            />
            <div className="bg-[linear-gradient(9deg,rgba(9,9,9,1)_0%,rgba(124,58,237,1)_100%)] bg-clip-text text-left font-['Rajdhani',Helvetica] text-2xl font-bold tracking-[0.60px] text-transparent [-webkit-text-fill-color:transparent] [text-fill-color:transparent]">
              ALL PROCESS S.A.C.
            </div>
          </div>
          <nav aria-label="Principal">
            <ul className="flex items-center gap-14">
              {navItems.map((item) => (
                <li key={item.label}>
                  <button
                    type="button"
                    className={`rotate-[-0.48deg] font-['Rajdhani',Helvetica] text-[22px] font-semibold tracking-[-0.22px] ${
                      item.active ? "text-blue-600" : "text-[#6b7280e6]"
                    }`}
                  >
                    {item.label}
                  </button>
                </li>
              ))}
            </ul>
          </nav>
          <div className="flex items-center gap-[18px]">
            <div className="flex h-[62px] items-center gap-3 rounded-[30px] border border-[#7c3aed66] bg-white px-3 py-2 shadow-[5px_4px_14px_1px_#7c3aed4c]">
              <div
                className="h-[52px] w-[52px] rounded-full bg-[url(/figmaAssets/avatars---3d-avatar-1.png)] bg-cover bg-[50%_50%]"
                aria-hidden="true"
              />
              <div className="font-['DM_Sans',Helvetica] text-xl font-bold tracking-[-0.80px] text-indigo-950">
                Trabajador
              </div>
              <Badge className="rounded-[30px] bg-[#7c3aed33] px-3 py-1 font-['DM_Sans',Helvetica] text-base font-bold tracking-[-0.64px] text-violet-600 hover:bg-[#7c3aed33]">
                Trabajador
              </Badge>
            </div>
            <Badge className="rounded-[20px] border border-[#ff0303] bg-[#ff00004c] px-4 py-2 font-['DM_Sans',Helvetica] text-xl font-bold tracking-[-0.80px] text-red-600 shadow-[5px_4px_14px_1px_#ff00004c] hover:bg-[#ff00004c]">
              Salir
            </Badge>
          </div>
        </div>
      </header>
      <section className="mx-auto flex w-full max-w-[1728px] flex-col px-[38px] pb-20 pt-7">
        <div className="ml-1 mt-1">
          <h1 className="bg-[linear-gradient(9deg,rgba(9,9,9,1)_0%,rgba(124,58,237,1)_100%)] bg-clip-text font-['Rajdhani',Helvetica] text-[40px] font-bold tracking-[1px] text-transparent [-webkit-text-fill-color:transparent] [text-fill-color:transparent]">
            GESTION DE PEDIDOS
          </h1>
          <p className="mt-1 rotate-[-0.48deg] font-['Rajdhani',Helvetica] text-xl font-semibold tracking-[-0.20px] text-[#6b7280e6]">
            Actualiza el estado de los pedidos
          </p>
        </div>
        <div className="mt-10 flex flex-wrap items-center gap-3">
          <div className="w-full max-w-[849px]">
            <Input
              defaultValue=""
              placeholder="🔍 Buscar por N° orden o cliente...."
              className="h-10 rounded-[10px] border-[#7c3aed66] bg-white font-['DM_Sans',Helvetica] text-base tracking-[-0.16px] text-[#000000cc] placeholder:text-[#0000004c]"
            />
          </div>
          <Select defaultValue="Todos los estados">
            <SelectTrigger className="h-10 w-[213px] rounded-[10px] border-[#7c3aed66] bg-white font-['DM_Sans',Helvetica] text-base font-normal tracking-[-0.16px] text-[#000000cc]">
              <SelectValue placeholder="Todos los estados" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="Todos los estados">
                Todos los estados
              </SelectItem>
              <SelectItem value="Pendiente">Pendiente</SelectItem>
              <SelectItem value="En camino">En camino</SelectItem>
              <SelectItem value="Entregado">Entregado</SelectItem>
            </SelectContent>
          </Select>
        </div>
        <Card className="mt-5 overflow-hidden rounded-[12px] border border-[#d8c8f3] bg-white shadow-none">
          <CardContent className="p-0">
            <Table>
              <TableHeader>
                <TableRow className="border-b border-[#d8c8f3] bg-violet-100 hover:bg-violet-100">
                  <TableHead className="h-[56px] border-r border-[#d8c8f3] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    N° ORDEN
                  </TableHead>
                  <TableHead className="h-[56px] border-r border-[#d8c8f3] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    FECHA
                  </TableHead>
                  <TableHead className="h-[56px] border-r border-[#d8c8f3] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    CLIENTE
                  </TableHead>
                  <TableHead className="h-[56px] border-r border-[#d8c8f3] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    PRODUCTOS
                  </TableHead>
                  <TableHead className="h-[56px] border-r border-[#d8c8f3] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    TOTAL
                  </TableHead>
                  <TableHead className="h-[56px] border-r border-[#d8c8f3] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    ESTADO ACTUAL
                  </TableHead>
                  <TableHead className="h-[56px] text-center font-['Rajdhani',Helvetica] text-sm font-semibold tracking-[-0.20px] text-violet-600">
                    ACCION
                  </TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {orders.map((order, index) => (
                  <TableRow
                    key={`${order.id}-${index}`}
                    className="border-0 hover:bg-transparent"
                  >
                    <TableCell className="py-3 text-center font-['DM_Sans',Helvetica] text-xl font-bold tracking-[-0.20px] text-[#4f5fc8]">
                      {order.id}
                    </TableCell>
                    <TableCell className="py-3 text-center font-['DM_Sans',Helvetica] text-xl font-semibold tracking-[-0.20px] text-[#000000b2]">
                      {order.date}
                    </TableCell>
                    <TableCell className="py-3 text-center font-['DM_Sans',Helvetica] text-xl font-semibold tracking-[-0.20px] text-[#000000b2]">
                      {order.client}
                    </TableCell>
                    <TableCell className="py-3 text-center font-['DM_Sans',Helvetica] text-xl font-semibold tracking-[-0.20px] text-[#000000b2]">
                      {order.products}
                    </TableCell>
                    <TableCell className="py-3 text-center font-['DM_Sans',Helvetica] text-xl font-extrabold tracking-[-0.20px] text-[#4f5fc8]">
                      {order.total}
                    </TableCell>
                    <TableCell className="py-3 text-center">
                      <Badge
                        className={`rounded-[20px] border px-3 py-1 font-['DM_Sans',Helvetica] text-base font-bold tracking-[-0.64px] ${order.badgeClass}`}
                      >
                        {order.badge}
                      </Badge>
                    </TableCell>
                    <TableCell className="py-3 text-center">
                      <Select defaultValue={order.status}>
                        <SelectTrigger className="ml-auto mr-auto h-10 w-[140px] rounded-[10px] border-[#7c3aed66] bg-white font-['DM_Sans',Helvetica] text-base font-normal tracking-[-0.16px] text-[#000000cc]">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="Pendiente">Pendiente</SelectItem>
                          <SelectItem value="En camino">En camino</SelectItem>
                          <SelectItem value="Entregado">Entregado</SelectItem>
                        </SelectContent>
                      </Select>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </section>
    </main>
  );
};
