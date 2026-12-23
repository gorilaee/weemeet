# Token cost report (cost-weighted)

- **Raw tokens:** 10.6M (10,614,055)
- **Cost-weighted:** 1.6M (1,553,600) cost-equivalent input tokens
- **Overstatement:** raw is **6.83x** the real cost (cache_read bills 0.1x; output 5x). Judge spend by the cost-weighted number.

| Token type | weight | raw | cost-weighted |
|---|---:|---:|---:|
| input_tokens | x1.00 | 394,809 | 394,809 |
| cache_creation_input_tokens | x1.25 | 0 | 0 |
| cache_read_input_tokens | x0.10 | 10,191,314 | 1,019,131 |
| output_tokens | x5.00 | 27,932 | 139,660 |

## By skill (cost-weighted, descending)

| Skill | turns | raw | cost-weighted | % of cost |
|---|---:|---:|---:|---:|
| mega-sdd:mega-sdd | 113 | 10,614,055 | 1,553,600 | 100.0% |

> Cost weights are Opus price ratios relative to 1 uncached input token (input x1, cache_creation x1.25, cache_read x0.1, output x5). The cost-weighted total is a price-faithful unit, not a raw count.
